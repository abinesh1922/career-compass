// API Base URL from environment variables
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

// Local storage keys
export const TOKEN_KEY = 'careercompass_token';
export const USER_KEY = 'careercompass_user';

// Job types
export const JOB_TYPES = {
    FULL_TIME: 'Full Time',
    PART_TIME: 'Part Time',
    CONTRACT: 'Contract',
    INTERNSHIP: 'Internship',
};

// Job status
export const JOB_STATUS = {
    ACTIVE: 'Active',
    INACTIVE: 'Inactive',
    CLOSED: 'Closed',
};
