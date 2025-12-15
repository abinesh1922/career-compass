import axios from './axios';

export const analyzeJobMatch = async (jobId) => {
    try {
        const response = await axios.post(`/jobs/${jobId}/analyze-match`);
        return response.data;
    } catch (error) {
        // Extract the actual error message from the backend
        const backendError = error.response?.data;
        if (backendError) {
            throw backendError; // This will have { success: false, message: "..." }
        }
        throw { success: false, message: error.message || 'Failed to analyze job match' };
    }
};
