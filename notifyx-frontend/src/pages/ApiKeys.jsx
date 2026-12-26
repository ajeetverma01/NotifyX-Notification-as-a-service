
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
    getApiKeys,
    createApiKey,
    revokeApiKey
} from "../services/apiKeyService";

function ApiKeys() {
    const { applicationId } = useParams();

    const [apiKeys, setApiKeys] = useState([]);
    const [keyName, setKeyName] = useState("");
    const [generatedKey, setGeneratedKey] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const fetchApiKeys = async () => {
        try {
            const data = await getApiKeys(applicationId);
            setApiKeys(data);
        } catch (err) {
            setError("Failed to load API keys.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchApiKeys();
    }, [applicationId]);

    const handleGenerate = async (e) => {
        e.preventDefault();
        setError("");
        setGeneratedKey("");

        try {
            const data = await createApiKey(applicationId, {
                name: keyName
            });

            setGeneratedKey(data.apiKey);
            setKeyName("");
            await fetchApiKeys();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Failed to generate API key."
            );
        }
    };

    const handleRevoke = async (id) => {
        if (!window.confirm("Are you sure you want to revoke this key?")) {
            return;
        }

        try {
            await revokeApiKey(applicationId, id);
            await fetchApiKeys();
        } catch (err) {
            setError("Failed to revoke API key.");
        }
    };

    const copyKey = async () => {
        await navigator.clipboard.writeText(generatedKey);
    };

    if (loading) {
        return <p>Loading API keys...</p>;
    }

    return (
        <div>
            <h1>API Key Management</h1>

            {error && <p style={{ color: "red" }}>{error}</p>}

            <h2>Generate API Key</h2>

            <form onSubmit={handleGenerate}>
                <input
                    type="text"
                    value={keyName}
                    onChange={(e) => setKeyName(e.target.value)}
                    placeholder="Enter key name"
                    required
                />

                <button type="submit">
                    Generate Key
                </button>
            </form>

            {generatedKey && (
                <div>
                    <h3>New API Key</h3>
                    <p>Copy this key now. It won't be shown again.</p>

                    <code>{generatedKey}</code>

                    <button onClick={copyKey}>
                        Copy Key
                    </button>
                </div>
            )}

            <h2>Existing API Keys</h2>

            {apiKeys.length === 0 ? (
                <p>No API keys found.</p>
            ) : (
                apiKeys.map((key) => (
                    <div key={key.id}>
                        <h3>{key.name}</h3>
                        <p>Prefix: {key.keyPrefix}</p>
                        <p>Status: {key.revoked ? "Revoked" : "Active"}</p>

                        {!key.revoked && (
                            <button onClick={() => handleRevoke(key.id)}>
                                Revoke
                            </button>
                        )}
                        
                    </div>
                ))
            )}
        </div>
    );
}

export default ApiKeys;
