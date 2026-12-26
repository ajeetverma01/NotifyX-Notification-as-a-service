
import api from "./api";

export const getApiKeys = async (applicationId) => {
    const response = await api.get(
        `/api/applications/${applicationId}/api-keys`
    );
    return response.data;
};

export const createApiKey = async (applicationId, data) => {
    const response = await api.post(
        `/api/applications/${applicationId}/api-keys`,
        data
    );
    return response.data;
};

export const revokeApiKey = async (applicationId, apiKeyId) => {
    await api.delete(
        `/api/applications/${applicationId}/api-keys/${apiKeyId}`
    );
};
