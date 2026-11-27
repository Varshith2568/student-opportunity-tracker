import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { authApi, getApiError } from "../services/api";
import { getCurrentUser, setCurrentUser } from "../utils/auth";

export default function Login() {
    const existing = getCurrentUser();
    const navigate = useNavigate();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    if (existing) {
        return <Navigate to={existing.role === "ADMIN" ? "/admin" : "/dashboard"} replace />;
    }

    const submit = async (event) => {
        event.preventDefault();
        setError("");

        if (!email.trim() || !password.trim()) {
            setError("Email and password are required.");
            return;
        }

        setLoading(true);
        try {
            const response = await authApi.login(email.trim(), password);
            const user = response.data;
            setCurrentUser(user);
            navigate(user.role === "ADMIN" ? "/admin" : "/dashboard");
        } catch (err) {
            setError(getApiError(err, "Invalid email or password."));
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-box">
                <h1>Student Opportunity Tracker</h1>
                <p>Sign in to browse internships, hackathons, workshops, and more.</p>

                {error && <div className="alert error">{error}</div>}

                <form className="form-grid" onSubmit={submit}>
                    <label>
                        Email
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="student@gmail.com"
                            required
                        />
                    </label>
                    <label>
                        Password
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="Enter password"
                            required
                        />
                    </label>
                    <button className="btn" type="submit" disabled={loading}>
                        {loading ? "Signing in..." : "Login"}
                    </button>
                </form>

                <div className="demo-creds">
                    Student: student@gmail.com / 1234
                    <br />
                    Admin: admin@gmail.com / admin123
                </div>
            </div>
        </div>
    );
}
