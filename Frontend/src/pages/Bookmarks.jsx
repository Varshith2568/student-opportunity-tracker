import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import LoadingSpinner from "../components/LoadingSpinner";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { bookmarkApi, getApiError } from "../services/api";
import { getCurrentUser } from "../utils/auth";
import { deadlineLabel, formatDate, urgencyClass } from "../utils/dates";

export default function Bookmarks() {
    const user = getCurrentUser();
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const load = async () => {
        setLoading(true);
        setError("");
        try {
            const response = await bookmarkApi.listByUser(user.id);
            setItems(response.data);
        } catch (err) {
            setError(getApiError(err, "Unable to load bookmarks."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const remove = async (id) => {
        try {
            await bookmarkApi.remove(id);
            setItems((current) => current.filter((item) => item.id !== id));
        } catch (err) {
            setError(getApiError(err, "Unable to remove bookmark."));
        }
    };

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>Bookmarks</h1>
                    <p>Opportunities you saved for later.</p>
                </div>
            </div>

            {error && <div className="alert error">{error}</div>}

            {loading ? (
                <LoadingSpinner label="Loading bookmarks..." />
            ) : items.length === 0 ? (
                <EmptyState title="Your saved opportunities will appear here." message="Browse the catalog and bookmark anything you want to revisit." />
            ) : (
                <div className="opportunity-grid">
                    {items.map((item) => (
                        <article key={item.id} className="opportunity-card">
                            <div className="card-top">
                                <StatusBadge value={item.opportunity?.type} kind="type" />
                                <span className={`deadline-pill ${urgencyClass(item.opportunity?.deadline)}`}>
                                    {deadlineLabel(item.opportunity?.deadline)}
                                </span>
                            </div>
                            <h3>{item.opportunity?.title}</h3>
                            <p className="org">{item.opportunity?.organization}</p>
                            <p className="meta">Deadline · {formatDate(item.opportunity?.deadline)}</p>
                            <div className="card-actions">
                                <Link className="btn secondary" to={`/opportunities/${item.opportunity?.id}`}>View Details</Link>
                                <button className="btn ghost" type="button" onClick={() => remove(item.id)}>Remove Bookmark</button>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </div>
    );
}
