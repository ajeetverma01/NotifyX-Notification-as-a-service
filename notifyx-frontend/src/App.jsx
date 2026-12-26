
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Applications from "./pages/Applications";
import ApiKeys from "./pages/ApiKeys";
import EmailTemplates from "./pages/EmailTemplates";
import Notifications from "./pages/Notifications";




function Dashboard() {
    return <h1>NotifyX Dashboard</h1>;
}

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />

                <Route element={<ProtectedRoute />}>
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/applications" element={<Applications />} />
                    <Route
                        path="/applications/:applicationId/api-keys"
                        element={<ApiKeys />}
                    />

                    <Route
                        path="/applications/:applicationId/templates"
                        element={<EmailTemplates />}
                    />

                    <Route
                        path="/applications/:applicationId/notifications"
                        element={<Notifications />}
                    />
                </Route>

                <Route path="/" element={<Navigate to="/dashboard" replace />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
