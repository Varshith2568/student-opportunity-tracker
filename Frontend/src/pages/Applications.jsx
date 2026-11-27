import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import LoadingSpinner from "../components/LoadingSpinner";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { applicationApi, getApiError } from "../services/api";
import { getCurrentUser } from "../utils/auth";
import { formatDate } from "../utils/dates";

const FILTERS = ["ALL", "INTERESTED", "APPLIED", "SHORTLISTED", "COMPLETED"];

export default function Applications() {
    const user = getCurrentUser();
    const [items, setItems] = useState([]);
    const [filter, setFilter] = useState("ALL");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const load = async () => {
        setLoading(true);
        setError("");
        try {
            const response = await applicationApi.listByUser(user.id);
            setItems(response.data);
        } catch (err) {
            setError(getApiError(err, "Unable to load applications."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const visible = useMemo(
        () => items.filter((item) => filter === "ALL" || item.status === filter),
        [items, filter]
    );

    const updateStatus = async (id, status) => {
        try {
            const response = await applicationApi.updateStatus(id, status);
            setItems((current) => current.map((item) => (item.id === id ? response.data : item)));
        } catch (err) {
            setError(getApiError(err, "Unable to update status."));
        }
    };

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>Applications</h1>
                    <p>Track every opportunity from interested to completed.</p>
                </div>
            </div>

            <div className="chip-row">
                {FILTERS.map((item) => (
                    <button
                        key={item}
                        type="button"
                        className={filter === item ? "active" : ""}
                        onClick={() => setFilter(item)}
                    >
                        {item === "ALL" ? "All" : item.charAt(0) + item.slice(1).toLowerCase()}
                    </button>
                ))}
            </div>

            {error && <div className="alert error">{error}</div>}

            {loading ? (
                <LoadingSpinner label="Loading applications..." />
            ) : visible.length === 0 ? (
                <EmptyState title="No applications yet." message="Open an opportunity and mark it as Interested or Applied." />
            ) : (
                <div className="table-wrap">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Opportunity</th>
                                <th>Organization</th>
                                <th>Type</th>
                                <th>Deadline</th>
                                <th>Current Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            {visible.map((item) => (
                                <tr key={item.id}>
                                    <td>
                                        <Link to={`/opportunities/${item.opportunity?.id}`}>
                                            {item.opportunity?.title}
                                        </Link>
                                    </td>
                                    <td>{item.opportunity?.organization}</td>
                                    <td><StatusBadge value={item.opportunity?.type} kind="type" /></td>
                                    <td>{formatDate(item.opportunity?.deadline)}</td>
                                    <td>
                                        <StatusBadge value={item.status} />
                                        <select
                                            value={item.status}
                                            onChange={(e) => updateStatus(item.id, e.target.value)}
                                            style={{ marginTop: 8, display: "block" }}
                                        >
                                            {FILTERS.filter((value) => value !== "ALL").map((status) => (
                                                <option key={status} value={status}>
                                                    {status.charAt(0) + status.slice(1).toLowerCase()}
                                                </option>
                                            ))}
                                        </select>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}
