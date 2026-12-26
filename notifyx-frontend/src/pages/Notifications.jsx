
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";

import { getTemplates } from "../services/emailTemplateService";
import { getNotificationById, getNotifications, sendNotification } from "../services/notificationService";

function Notifications() {
    const { applicationId } = useParams();

    const [templates, setTemplates] = useState([]);
    const [apiKey, setApiKey] = useState("");

    const [mode, setMode] = useState("direct");

    const [formData, setFormData] = useState({
        recipient: "",
        subject: "",
        body: "",
        templateId: "",
        data: {}
    });

    const [result, setResult] = useState(null);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const [notifications, setNotifications] = useState([]);
    const [selectedNotification, setSelectedNotification] = useState(null);

    useEffect(() => {
        const fetchTemplates = async () => {
            try {
                const data = await getTemplates(applicationId);
                setTemplates(data);
            } catch (err) {
                setError("Failed to load email templates.");
            }
        };

        fetchTemplates();
    }, [applicationId]);



    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");
        setResult(null);

        if (!apiKey.trim()) {
            setError("Please enter your application API key.");
            return;
        }

        setLoading(true);

        try {
            let payload;

            if (mode === "direct") {
                payload = {
                    recipient: formData.recipient,
                    subject: formData.subject,
                    body: formData.body
                };
            } else {
                payload = {
                    recipient: formData.recipient,
                    templateId: Number(formData.templateId),
                    data: formData.data
                };
            }

            const response = await sendNotification(payload, apiKey);

            setResult(response);

            await fetchNotifications();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Failed to send notification."
            );
        } finally {
            setLoading(false);
        }
    };


    const fetchNotifications = async () => {
        try {
            const data = await getNotifications(applicationId);
            setNotifications(data);
        } catch (err) {
            console.error("Failed to load notification history:", err);
        }
    };

    useEffect(() => {
        const loadNotifications = async () => {
            await fetchNotifications();
        };

        const interval = setInterval(loadNotifications, 5000);

        loadNotifications();

        return () => clearInterval(interval);
    }, [applicationId]);

    const handleViewDetails = async (notificationId) => {
        console.log("Clicked notification ID:", notificationId);
        try {
            const data = await getNotificationById(
                applicationId,
                notificationId
            );

            console.log("Notification details:", data);
            setSelectedNotification(data);
        } catch (err) {
            console.error("Details API error:", err);

            setError("Failed to load notification details.");
        }
    };

    return (
        <div>
            <h1>Send Notification</h1>

            {error && <p style={{ color: "red" }}>{error}</p>}

            <form onSubmit={handleSubmit}>

                <div>
                    <label>Application API Key</label>
                    <input
                        type="password"
                        value={apiKey}
                        onChange={(e) => setApiKey(e.target.value)}
                        placeholder="Enter your application API key"
                        required
                    />
                </div>

                <div>
                    <label>Recipient Email</label>
                    <input
                        type="email"
                        name="recipient"
                        value={formData.recipient}
                        onChange={handleChange}
                        placeholder="recipient@example.com"
                        required
                    />
                </div>

                <div>
                    <label>Notification Type</label>

                    <select
                        value={mode}
                        onChange={(e) => {
                            setMode(e.target.value);
                            setFormData({
                                recipient: formData.recipient,
                                subject: "",
                                body: "",
                                templateId: "",
                                data: {}
                            });
                        }}
                    >
                        <option value="direct">Direct Email</option>
                        <option value="template">Email Template</option>
                    </select>
                </div>

                {mode === "direct" ? (
                    <>
                        <div>
                            <label>Subject</label>
                            <input
                                type="text"
                                name="subject"
                                value={formData.subject}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div>
                            <label>Email Body</label>
                            <textarea
                                name="body"
                                value={formData.body}
                                onChange={handleChange}
                                required
                            />
                        </div>
                    </>
                ) : (
                    <>
                        <div>
                            <label>Select Template</label>

                            <select
                                name="templateId"
                                value={formData.templateId}
                                onChange={handleChange}
                                required
                            >
                                <option value="">Choose a template</option>

                                {templates.map((template) => (
                                    <option
                                        key={template.id}
                                        value={template.id}
                                    >
                                        {template.name}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div>
                            <label>Template Data (JSON)</label>

                            <textarea
                                placeholder='{"name": "Ajeet"}'
                                value={JSON.stringify(formData.data)}
                                onChange={(e) => {
                                    try {
                                        setFormData({
                                            ...formData,
                                            data: JSON.parse(e.target.value)
                                        });
                                    } catch {
                                        // Wait until valid JSON is entered
                                    }
                                }}
                            />
                        </div>
                    </>
                )}

                <button type="submit" disabled={loading}>
                    {loading ? "Sending..." : "Send Notification"}
                </button>

            </form>

            {result && (
                <div>
                    <h2>Notification Created</h2>
                    <p>ID: {result.id}</p>
                    <p>Status: {result.status}</p>
                    <p>Recipient: {result.recipient}</p>
                    <p>Subject: {result.subject}</p>
                </div>
            )}

            <div>
                <h2>Notification History</h2>

                {notifications.length === 0 ? (
                    <p>No notifications found.</p>
                ) : (
                    notifications.map((notification) => (
                        <div
                            key={notification.id}
                            onClick={() => handleViewDetails(notification.id)}
                        >
                            <p><strong>ID:</strong> {notification.id}</p>
                            <p><strong>Recipient:</strong> {notification.recipient}</p>
                            <p><strong>Subject:</strong> {notification.subject}</p>
                            <p><strong>Status:</strong> {notification.status}</p>
                            <hr />
                        </div>
                    ))
                )}
            </div>

            {selectedNotification && (
                <div>
                    <h2>Notification Details</h2>

                    <p>ID: {selectedNotification.id}</p>
                    <p>Recipient: {selectedNotification.recipient}</p>
                    <p>Subject: {selectedNotification.subject}</p>
                    <p>Status: {selectedNotification.status}</p>
                    <p>Created At: {selectedNotification.createdAt}</p>

                    <button onClick={() => setSelectedNotification(null)}>
                        Close Details
                    </button>
                </div>
            )}
        </div>
    );

}

export default Notifications;
