import axios from './axios';

/**
 * Get user profile
 */
export const getProfile = async () => {
    const response = await axios.get('/users/me');
    return response.data;
};

/**
 * Update user profile
 */
export const updateProfile = async (userData) => {
    const response = await axios.put('/users/me', userData);
    return response.data;
};

/**
 * Upload resume
 */
export const uploadResume = async (file, onUploadProgress) => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await axios.post('/users/me/resume', formData, {
        headers: {
            'Content-Type': 'multipart/form-data',
        },
        onUploadProgress: onUploadProgress ? (progressEvent) => {
            const percentCompleted = Math.round(
                (progressEvent.loaded * 100) / progressEvent.total
            );
            onUploadProgress(percentCompleted);
        } : undefined,
    });

    return response.data;
};

/**
 * Download resume
 */
export const downloadResume = async () => {
    const response = await axios.get('/users/me/resume', {
        responseType: 'blob',
    });

    // Create download link
    const url = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = url;

    // Extract filename from content-disposition header if available
    const contentDisposition = response.headers['content-disposition'];
    let filename = 'resume.pdf';
    if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename="(.+)"/);
        if (filenameMatch) {
            filename = filenameMatch[1];
        }
    }

    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);

    return response;
};

/**
 * Delete resume
 */
export const deleteResume = async () => {
    const response = await axios.delete('/users/me/resume');
    return response.data;
};
