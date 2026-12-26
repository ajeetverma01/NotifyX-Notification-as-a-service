
import api from "./api";

export const getTemplates = async (applicationId) => {
    const response = await api.get(
        `/api/applications/${applicationId}/templates`
    );
    return response.data;
};

export const getTemplateById = async (applicationId, templateId) => {
    const response = await api.get(
        `/api/applications/${applicationId}/templates/${templateId}`
    );
    return response.data;
};

export const createTemplate = async (applicationId, data) => {
    const response = await api.post(
        `/api/applications/${applicationId}/templates`,
        data
    );
    return response.data;
};

export const updateTemplate = async (applicationId, templateId, data) => {
    const response = await api.put(
        `/api/applications/${applicationId}/templates/${templateId}`,
        data
    );
    return response.data;
};

export const deleteTemplate = async (applicationId, templateId) => {
    await api.delete(
        `/api/applications/${applicationId}/templates/${templateId}`
    );
};
