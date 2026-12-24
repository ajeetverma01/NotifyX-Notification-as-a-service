
import axios from "axios";
import {
    getAccessToken,
    getRefreshToken,
    saveTokens,
    clearTokens
} from "./tokenService";

const api = axios.create({
    baseURL: "http://localhost:8080",
    headers: {
        "Content-Type": "application/json",
    },
});

// Automatically attach access token
api.interceptors.request.use((config) => {
    const token = getAccessToken();

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});



// Handle expired access tokens
api.interceptors.response.use(
    (response) => response,

    async (error) => {
        const originalRequest = error.config;

        if (
            error.response?.status === 401 &&
            !originalRequest._retry &&
            !originalRequest.url.includes("/api/auth/login") &&
            !originalRequest.url.includes("/api/auth/refresh") &&
            !originalRequest.url.includes("/api/auth/register")
        ) {
            originalRequest._retry = true;

            try {
                const refreshToken = getRefreshToken();

                if (!refreshToken) {
                    throw new Error("Refresh token not found");
                }

                const response = await axios.post(
                    "http://localhost:8080/api/auth/refresh",
                    { refreshToken }
                );

                saveTokens(response.data);

                originalRequest.headers.Authorization =
                    `Bearer ${response.data.accessToken}`;

                return api(originalRequest);

            } catch (refreshError) {
                clearTokens();
                window.location.href = "/login";

                return Promise.reject(refreshError);
            }
        }

        return Promise.reject(error);
    }
);


export default api;
