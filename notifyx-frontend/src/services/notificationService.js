
import api from "./api";

// Get notification history
export const getNotifications = async (applicationId) => {
    const response = await api.get(
        `/api/applications/${applicationId}/notifications`
    );

    return response.data;
};

// Get individual notification status
export const getNotificationById = async (
    applicationId,
    notificationId
) => {
    const response = await api.get(
        `/api/applications/${applicationId}/notifications/${notificationId}`
    );

    return response.data;
};

// Send notification using Application API Key
export const sendNotification = async (data, apiKey) => {
    const response = await api.post(
        "/api/notifications",
        data,
        {
            headers: {
                "X-API-KEY": apiKey
            }
        }
    );

    return response.data;
};
