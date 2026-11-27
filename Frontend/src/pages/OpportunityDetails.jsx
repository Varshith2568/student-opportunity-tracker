import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import LoadingSpinner from "../components/LoadingSpinner";
import StatusBadge from "../components/StatusBadge";
import { applicationApi, bookmarkApi, getApiError, opportunityApi } from "../services/api";
import { getCurrentUser } from "../utils/auth";
import { deadlineLabel, formatDate, urgencyClass } from "../utils/dates";

const STATUSES = ["INTERESTED", "APPLIED", "SHORTLISTED", "COMPLETED"];

export default function OpportunityDetails() {
    const { id } = useParams();
    const user = getCurrentUser();
    const [opportunity, setOpportunity] = useState(null);
    const [bookmark, setBookmark] = useState(null);
    const [application, setApplication] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const load = async () => {
        setLoading(true);
        setError("");
        try {
            const [opp, saved, tracked] = await Promise.all([
                opportunityApi.getById(id),
                bookmarkApi.check(user.id, id),
                applicationApi.check(user.id, id)
            ]);
            setOpportunity(opp.data);
            setBookmark(saved.data?.bookmarked ? saved.data : null);
            setApplication(tracked.status === 204 ? null : tracked.data || null);
        } catch (err) {
            setError(getApiError(err, "Unable to load opportunity details."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [id]);

    const addBookmark = async () => {
        try {
            const response = await bookmarkApi.create(user.id, Number(id));
            setBookmark({ bookmarked: true, bookmarkId: response.data.id });
            setMessage("Opportunity bookmarked.");
        } catch (err) {
            setError(getApiError(err, "Unable to bookmark this opportunity."));
        }
    };

    const track = async (status) => {
        try {
            if (application) {
                const response = await applicationApi.updateStatus(application.id, status);
                setApplication(response.data);
            } else {
                const response = await applicationApi.create(user.id, Number(id), status);
                setApplication(response.data);
            }
            setMessage(`Status set to ${status.replace("_", " ").toLowerCase()}.`);
        } catch (err) {
            setError(getApiError(err, "Unable to update application status."));
        }
    };

    if (loading) {
        return <div className="page"><LoadingSpinner label="Loading opportunity..." /></div>;
    }

    if (!opportunity) {
        return (
            <div className="page">
                <div className="alert error">{error || "Opportunity not found."}</div>
                <Link to="/opportunities">Back to opportunities</Link>
            </div>
        );
    }

    return (
        <div className="page">
            <Link to="/opportunities" className="muted">← Back to opportunities</Link>
            {error && <div className="alert error" style={{ marginTop: 16 }}>{error}</div>}
            {message && <div className="alert success" style={{ marginTop: 16 }}>{message}</div>}

            <div className="details-layout" style={{ marginTop: 16 }}>
                <article className="details-panel card">
                    <StatusBadge value={opportunity.type} kind="type" />
                    <h1 style={{ margin: "12px 0 6px" }}>{opportunity.title}</h1>
                    <p className="org">{opportunity.organization}</p>
                    <p>{opportunity.description}</p>
                    <div className="skill-row">
                        {opportunity.skills?.split(",").map((skill) => (
                            <span key={skill} className="skill-chip">{skill.trim()}</span>
                        ))}
                    </div>
                    <p className="meta">Deadline · {formatDate(opportunity.deadline)}</p>
                    <span className={`deadline-pill ${urgencyClass(opportunity.deadline)}`}>
                        {deadlineLabel(opportunity.deadline)}
                    </span>
                </article>

                <aside className="details-panel card">
                    <h3>Take action</h3>
                    <p className="muted" style={{ margin: "8px 0 16px" }}>Save this opportunity or track your application status.</p>

                    <div className="card-actions">
                        <button className="btn ghost" type="button" onClick={addBookmark} disabled={Boolean(bookmark?.bookmarked)}>
                            {bookmark?.bookmarked ? "Bookmarked" : "Bookmark"}
                        </button>
                        <button className="btn secondary" type="button" onClick={() => track("INTERESTED")}>
                            Mark as Interested
                        </button>
                        <button className="btn" type="button" onClick={() => track("APPLIED")}>
                            Mark as Applied
                        </button>
                        {opportunity.applicationLink && (
                            <a className="btn secondary" href={opportunity.applicationLink} target="_blank" rel="noreferrer">
                                Apply Now
                            </a>
                        )}
                    </div>

                    {application && (
                        <div style={{ marginTop: 24 }}>
                            <p className="muted">Current status</p>
                            <div style={{ margin: "8px 0 12px" }}>
                                <StatusBadge value={application.status} />
                            </div>
                            <select
                                value={application.status}
                                onChange={(e) => track(e.target.value)}
                            >
                                {STATUSES.map((status) => (
                                    <option key={status} value={status}>{status.charAt(0) + status.slice(1).toLowerCase()}</option>
                                ))}
                            </select>
                        </div>
                    )}
                </aside>
            </div>
        </div>
    );
}
