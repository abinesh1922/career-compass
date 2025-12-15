import axios from './axios';

/**
 * Get all jobs with optional match scores
 * @param {boolean} includeMatch - Include match scores for authenticated users
 * @param {string} sortBy - Sort criterion ('match' to sort by match score)
 */
export const getAllJobs = async (includeMatch = true, sortBy = 'match') => {
    const params = new URLSearchParams();
    if (includeMatch) params.append('includeMatch', 'true');
    if (sortBy) params.append('sortBy', sortBy);

    const response = await axios.get(`/jobs${params.toString() ? '?' + params.toString() : ''}`);
    return response.data;
};

/**
 * Get active jobs only
 */
export const getActiveJobs = async () => {
    const response = await axios.get('/jobs/active');
    return response.data;
};

/**
 * Get job by ID
 */
export const getJobById = async (id) => {
    const response = await axios.get(`/jobs/${id}`);
    return response.data;
};

/**
 * Search jobs by keyword
 */
export const searchJobs = async (keyword) => {
    const response = await axios.get(`/jobs/search?keyword=${encodeURIComponent(keyword)}`);
    return response.data;
};

/**
 * Get jobs by status
 */
export const getJobsByStatus = async (status) => {
    const response = await axios.get(`/jobs/status/${status}`);
    return response.data;
};

/**
 * Get jobs by company
 */
export const getJobsByCompany = async (company) => {
    const response = await axios.get(`/jobs/company/${encodeURIComponent(company)}`);
    return response.data;
};

/**
 * Create a new job (admin only)
 */
export const createJob = async (jobData) => {
    const response = await axios.post('/jobs', jobData);
    return response.data;
};

/**
 * Update a job (admin only)
 */
export const updateJob = async (id, jobData) => {
    const response = await axios.put(`/jobs/${id}`, jobData);
    return response.data;
};

/**
 * Delete a job (admin only)
 */
export const deleteJob = async (id) => {
    const response = await axios.delete(`/jobs/${id}`);
    return response.data;
};
