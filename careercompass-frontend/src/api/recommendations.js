import axios from './axios';

/**
 * Get personalized job recommendations
 */
export const getRecommendations = async (limit = 10) => {
    const response = await axios.get(`/ai/recommendations?limit=${limit}`);
    return response.data;
};

/**
 * Get custom recommendations based on skills and experience
 */
export const getCustomRecommendations = async (data) => {
    const response = await axios.post('/ai/recommendations/custom', data);
    return response.data;
};
