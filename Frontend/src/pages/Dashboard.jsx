import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import StatCard from "../components/StatCard";
import LoadingSpinner from "../components/LoadingSpinner";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { dashboardApi, getApiError } from "../services/api";
import { getCurrentUser } from "../utils/auth";
import { deadlineLabel, formatDate, urgencyClass } from "../utils/dates";

export default function Dashboard() {
    const user = getCurrentUser();
    const [data, setData] = useState(null);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const load = async () => {
            try {
                const response = await dashboardApi.get(user.id);
                setData(response.data);
            } catch (err) {
                setError(getApiError(err, "Unable to load dashboard. Please make sure the backend is running."));
            } finally {
                setLoading(false);
            }
        };
        load();
    }, [user.id]);

    if (loading) {
        return <div className="page"><LoadingSpinner label="Loading dashboard..." /></div>;
    }

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>Welcome back, {user.name.split(" ")[0]}</h1>
                    <p>Track internships, events, and certifications from one dashboard.</p>
                </div>
                <Link className="btn" to="/opportunities">Explore Opportunities</Link>
            </div>

            {error && <div className="alert error">{error}</div>}

            {data && (
                <>
                    <div className="stats">
                        <StatCard label="Total Opportunities" value={data.totalOpportunities} tone="blue" />
                        <StatCard label="Bookmarked" value={data.bookmarkedCount} tone="violet" />
                        <StatCard label="Interested" value={data.interestedCount} tone="sky" />
                        <StatCard label="Applied" value={data.appliedCount} tone="amber" />
                        <StatCard label="Shortlisted" value={data.shortlistedCount} tone="green" />
                        <StatCard label="Completed" value={data.completedCount} tone="slate" />
                    </div>

                    {data.closingSoon?.length > 0 && (
                        <>
                            <div className="section-title">
                                <h2>Closing Soon</h2>
                            </div>
                            <div className="closing-grid">
                                {data.closingSoon.map((item) => (
                                    <Link key={item.id} to={`/opportunities/${item.id}`} className="deadline-item card">
                                        <div>
                                            <StatusBadge value={item.type} kind="type" />
                                            <h3>{item.title}</h3>
                                            <p className="muted">{item.organization}</p>
                                        </div>
                                        <span className={`deadline-pill ${urgencyClass(item.deadline)}`}>
                                            {deadlineLabel(item.deadline)}
                                        </span>
                                    </Link>
                                ))}
                            </div>
                        </>
                    )}

                    <div className="section-title">
                        <h2>Upcoming Deadlines</h2>
                    </div>
                    {data.upcomingDeadlines?.length === 0 ? (
                        <EmptyState title="No upcoming deadlines" message="Browse opportunities and start tracking the ones you care about." />
                    ) : (
                        <div className="deadline-list">
                            {data.upcomingDeadlines.map((item) => (
                                <Link key={item.id} className="deadline-item card" to={`/opportunities/${item.id}`}>
                                    <div>
                                        <h3>{item.title}</h3>
                                        <p className="muted">{item.organization} · {formatDate(item.deadline)}</p>
                                    </div>
                                    <div>
                                        <StatusBadge value={item.type} kind="type" />
                                        <span className={`deadline-pill ${urgencyClass(item.deadline)}`} style={{ marginLeft: 8 }}>
                                            {deadlineLabel(item.deadline)}
                                        </span>
                                    </div>
                                </Link>
                            ))}
                        </div>
                    )}
                </>
            )}
        </div>
    );
}
