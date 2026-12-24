
import { createContext, useContext, useEffect, useState } from "react";
import * as authService from "../services/authService";
import api from "../services/api";
import {
    saveTokens,
    getAccessToken,
    getRefreshToken,
    clearTokens
} from "../services/tokenService";

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    // Check existing login when application starts
    useEffect(() => {
        const checkAuth = async () => {
            if (!getAccessToken()) {
                setLoading(false);
                return;
            }

            try {
                const response = await api.get("/api/auth/me");
                setUser(response.data);
            } catch (error) {
                clearTokens();
                setUser(null);
            } finally {
                setLoading(false);
            }
        };

        checkAuth();
    }, []);

    // Login
    const login = async (credentials) => {
        const data = await authService.login(credentials);

        saveTokens(data);

        const response = await api.get("/api/auth/me");
        setUser(response.data);
    };

    // Register
    const register = async (userData) => {
        return await authService.register(userData);
    };

    // Logout
    const logout = async () => {
        try {
            const refreshToken = getRefreshToken();

            if (refreshToken) {
                await authService.logout(refreshToken);
            }
        } finally {
            clearTokens();
            setUser(null);
        }
    };

    return (
        <AuthContext.Provider
            value={{ user, loading, login, register, logout }}
        >
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
