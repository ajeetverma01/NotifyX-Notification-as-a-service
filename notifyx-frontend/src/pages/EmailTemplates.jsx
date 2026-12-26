
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";

import {
    getTemplates,
    createTemplate,
    updateTemplate,
    deleteTemplate
} from "../services/emailTemplateService";

function EmailTemplates() {
    const { applicationId } = useParams();

    const [templates, setTemplates] = useState([]);
    const [editingId, setEditingId] = useState(null);

    const [formData, setFormData] = useState({
        name: "",
        subject: "",
        body: ""
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const fetchTemplates = async () => {
        try {
            const data = await getTemplates(applicationId);
            setTemplates(data);
        } catch (err) {
            setError("Failed to load templates.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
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

        try {
            if (editingId) {
                await updateTemplate(
                    applicationId,
                    editingId,
                    formData
                );
            } else {
                await createTemplate(applicationId, formData);
            }

            setFormData({
                name: "",
                subject: "",
                body: ""
            });

            setEditingId(null);
            await fetchTemplates();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Template operation failed."
            );
        }
    };

    const handleEdit = (template) => {
        setEditingId(template.id);

        setFormData({
            name: template.name,
            subject: template.subject,
            body: template.body
        });
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Delete this template?")) return;

        try {
            await deleteTemplate(applicationId, id);
            await fetchTemplates();
        } catch (err) {
            setError("Failed to delete template.");
        }
    };

    if (loading) return <p>Loading templates...</p>;

    return (
        <div>
            <h1>Email Templates</h1>

            {error && <p style={{ color: "red" }}>{error}</p>}

            <h2>{editingId ? "Update Template" : "Create Template"}</h2>

            <form onSubmit={handleSubmit}>
                <input
                    type="text"
                    name="name"
                    placeholder="Template name"
                    value={formData.name}
                    onChange={handleChange}
                    maxLength={100}
                    required
                />

                <input
                    type="text"
                    name="subject"
                    placeholder="Email subject"
                    value={formData.subject}
                    onChange={handleChange}
                    maxLength={255}
                    required
                />

                <textarea
                    name="body"
                    placeholder="Email body. Use {{name}} for dynamic values."
                    value={formData.body}
                    onChange={handleChange}
                    required
                />

                <button type="submit">
                    {editingId ? "Update Template" : "Create Template"}
                </button>

                {editingId && (
                    <button
                        type="button"
                        onClick={() => {
                            setEditingId(null);
                            setFormData({
                                name: "",
                                subject: "",
                                body: ""
                            });
                        }}
                    >
                        Cancel
                    </button>
                )}
            </form>

            <h2>Your Templates</h2>

            {templates.length === 0 ? (
                <p>No templates created yet.</p>
            ) : (
                templates.map((template) => (
                    <div key={template.id}>
                        <h3>{template.name}</h3>
                        <p>Subject: {template.subject}</p>
                        <p>{template.body}</p>

                        <button onClick={() => handleEdit(template)}>
                            Edit
                        </button>

                        <button onClick={() => handleDelete(template.id)}>
                            Delete
                        </button>
                    </div>
                ))
            )}
        </div>
    );
}

export default EmailTemplates;
