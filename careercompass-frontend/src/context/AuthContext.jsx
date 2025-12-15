import { createContext, useContext, useState, useEffect } from 'react';
import * as authAPI from '../api/auth';
import { saveToken, getToken, removeToken } from '../utils/token';

const AuthContext = createContext(null);

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
};

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [token, setToken] = useState(getToken());
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // Check if user is authenticated
    const isAuthenticated = token !== null;

    // Load user from token on mount
    useEffect(() => {
        const initAuth = () => {
            const savedToken = getToken();
            if (savedToken) {
                setToken(savedToken);
                // User data is in the token response, we'll get it on login/register
            }
            setLoading(false);
        };

        initAuth();
    }, []);

    // Login function
    const login = async (email, password) => {
        try {
            setLoading(true);
            setError(null);

            const response = await authAPI.login({ email, password });

            if (response.success && response.data) {
                const { token: newToken, ...userData } = response.data;
                setToken(newToken);
                setUser(userData);
                saveToken(newToken);
                return { success: true };
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (err) {
            const errorMessage = err.message || 'Login failed';
            setError(errorMessage);
            return { success: false, error: errorMessage };
        } finally {
            setLoading(false);
        }
    };

    // Register function
    const register = async (userData) => {
        try {
            setLoading(true);
            setError(null);

            const response = await authAPI.register(userData);

            if (response.success && response.data) {
                const { token: newToken, ...userInfo } = response.data;
                setToken(newToken);
                setUser(userInfo);
                saveToken(newToken);
                return { success: true };
            } else {
                throw new Error(response.message || 'Registration failed');
            }
        } catch (err) {
            const errorMessage = err.message || 'Registration failed';
            setError(errorMessage);
            return { success: false, error: errorMessage };
        } finally {
            setLoading(false);
        }
    };

    // Logout function
    const logout = () => {
        setUser(null);
        setToken(null);
        removeToken();
    };

    // Update user function (for profile updates, resume uploads, etc.)
    const updateUser = (userData) => {
        setUser(prevUser => ({
            ...prevUser,
            ...userData
        }));
    };

    const value = {
        user,
        token,
        loading,
        error,
        isAuthenticated,
        login,
        register,
        logout,
        updateUser,
    };

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
