
import api from "./api";

export const login = async (credentials) => {
    const response = await api.post("/api/auth/login", credentials);

    return response.data;
};

export const register = async (userData) => {
    const response = await api.post("/api/auth/register", userData);

    return response.data;
};

export const refreshToken = async (token) => {
    const response = await api.post("/api/auth/refresh", {
        refreshToken: token,
    });

    return response.data;
};

export const logout = async (token) => {
    const accessToken = localStorage.getItem("accessToken");

    const response = await api.post(
        "/api/auth/logout",
        { refreshToken: token },
        {
            headers: {
                Authorization: `Bearer ${accessToken}`,
            },
        }
    );

    return response.data;
};
