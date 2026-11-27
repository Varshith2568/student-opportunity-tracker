import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import StatCard from "../components/StatCard";
import LoadingSpinner from "../components/LoadingSpinner";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { getApiError, opportunityApi } from "../services/api";
import { formatDate } from "../utils/dates";

export default function AdminDashboard() {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const load = async () => {
        setLoading(true);
        setError("");
        try {
            const response = await opportunityApi.list();
            setItems(response.data);
        } catch (err) {
            setError(getApiError(err, "Unable to load opportunities. Please make sure the backend is running."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
    }, []);

    const counts = useMemo(() => {
        const byType = (type) => items.filter((item) => item.type === type).length;
        return {
            total: items.length,
            INTERNSHIP: byType("INTERNSHIP"),
            WORKSHOP: byType("WORKSHOP"),
            HACKATHON: byType("HACKATHON"),
            CERTIFICATION: byType("CERTIFICATION"),
            COMPETITION: byType("COMPETITION")
        };
    }, [items]);

    const remove = async (id) => {
        if (!window.confirm("Are you sure you want to delete this opportunity?")) {
            return;
        }
        try {
            await opportunityApi.remove(id);
            setItems((current) => current.filter((item) => item.id !== id));
            setMessage("Opportunity deleted.");
        } catch (err) {
            setError(getApiError(err, "Unable to delete opportunity."));
        }
    };

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>Admin Dashboard</h1>
                    <p>Manage the opportunity catalog students will browse.</p>
                </div>
                <Link className="btn" to="/admin/add">+ Add Opportunity</Link>
            </div>

            {error && <div className="alert error">{error}</div>}
            {message && <div className="alert success">{message}</div>}

            {loading ? (
                <LoadingSpinner label="Loading admin dashboard..." />
            ) : (
                <>
                    <div className="stats">
                        <StatCard label="Total Opportunities" value={counts.total} tone="blue" />
                        <StatCard label="Internships" value={counts.INTERNSHIP} tone="sky" />
                        <StatCard label="Workshops" value={counts.WORKSHOP} tone="violet" />
                        <StatCard label="Hackathons" value={counts.HACKATHON} tone="amber" />
                        <StatCard label="Certifications" value={counts.CERTIFICATION} tone="green" />
                        <StatCard label="Competitions" value={counts.COMPETITION} tone="slate" />
                    </div>

                    {items.length === 0 ? (
                        <EmptyState title="No opportunities yet." message="Add the first opportunity to populate the student catalog." />
                    ) : (
                        <div className="table-wrap">
                            <table className="table">
                                <thead>
                                    <tr>
                                        <th>Title</th>
                                        <th>Organization</th>
                                        <th>Type</th>
                                        <th>Deadline</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {items.map((item) => (
                                        <tr key={item.id}>
                                            <td>{item.title}</td>
                                            <td>{item.organization}</td>
                                            <td><StatusBadge value={item.type} kind="type" /></td>
                                            <td>{formatDate(item.deadline)}</td>
                                            <td>
                                                <div className="card-actions">
                                                    <Link className="btn secondary" to={`/admin/edit/${item.id}`}>Edit</Link>
                                                    <button className="btn danger" type="button" onClick={() => remove(item.id)}>Delete</button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </>
            )}
        </div>
    );
}
