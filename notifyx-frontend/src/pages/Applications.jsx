
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
// import { getApplications, createApplication } from "../services/applicationService";
import {
    getApplications,
    createApplication,
    updateApplication,
    deleteApplication
} from "../services/applicationService";

function Applications() {
    const [applications, setApplications] = useState([]);
    const [formData, setFormData] = useState({
        name: "",
        description: ""
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const navigate = useNavigate();

    const fetchApplications = async () => {
        try {
            const data = await getApplications();
            setApplications(data);
        } catch (err) {
            setError("Failed to load applications.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchApplications();
    }, []);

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
                await updateApplication(editingId, formData);
            } else {
                await createApplication(formData);
            }

            setFormData({
                name: "",
                description: ""
            });

            setEditingId(null);
            await fetchApplications();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Operation failed."
            );
        }
    };



    const [editingId, setEditingId] = useState(null);

    const handleEdit = (app) => {
        setEditingId(app.id);
        setFormData({
            name: app.name,
            description: app.description || ""
        });
    };

    const handleDelete = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this application?"
        );

        if (!confirmed) return;

        try {
            await deleteApplication(id);
            await fetchApplications();
        } catch (err) {
            setError("Failed to delete application.");
        }
    };


    if (loading) {
        return <p>Loading applications...</p>;
    }



    return (
        <div>
            <h1>My Applications</h1>

            {error && <p style={{ color: "red" }}>{error}</p>}

            <h2>{editingId ? "Update Application" : "Create Application"}</h2>
            <form onSubmit={handleSubmit}>
                <input
                    type="text"
                    name="name"
                    placeholder="Application name"
                    value={formData.name}
                    onChange={handleChange}
                    required
                />

                <textarea
                    name="description"
                    placeholder="Application description"
                    value={formData.description}
                    onChange={handleChange}
                />

                <button type="submit">Create Application</button>
                {editingId && (
                    <button
                        type="button"
                        onClick={() => {
                            setEditingId(null);
                            setFormData({ name: "", description: "" });
                        }}
                    >
                        Cancel
                    </button>
                )}
            </form>

            <h2>Your Applications</h2>

            {applications.length === 0 ? (
                <p>No applications created yet.</p>
            ) : (
                applications.map((app) => (
                    <div key={app.id}>

                        <h3>{app.name}</h3>
                        <p>{app.description}</p>
                        <p>Application ID: {app.id}</p>
                        <button onClick={() => handleEdit(app)}>
                            Edit
                        </button>

                        <button onClick={() => handleDelete(app.id)}>
                            Delete
                        </button>
                        <button
                            onClick={() =>
                                navigate(`/applications/${app.id}/api-keys`)
                            }
                        >
                            Manage API Keys
                        </button>

                        <button
                            onClick={() =>
                                navigate(`/applications/${app.id}/templates`)
                            }
                        >
                            Manage Email Templates
                        </button>
                    </div>
                ))
            )}
        </div>
    );
}

export default Applications;
