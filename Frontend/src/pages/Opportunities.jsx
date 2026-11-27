import { useEffect, useMemo, useState } from "react";
import OpportunityCard from "../components/OpportunityCard";
import LoadingSpinner from "../components/LoadingSpinner";
import EmptyState from "../components/EmptyState";
import { applicationApi, bookmarkApi, getApiError, opportunityApi } from "../services/api";
import { getCurrentUser } from "../utils/auth";

const TYPES = ["ALL", "INTERNSHIP", "WORKSHOP", "HACKATHON", "CERTIFICATION", "COMPETITION"];
const DEADLINES = [
    { value: "ALL", label: "All" },
    { value: "NEXT_7_DAYS", label: "Next 7 days" },
    { value: "NEXT_30_DAYS", label: "Next 30 days" },
    { value: "LATER", label: "Later" },
    { value: "EXPIRED", label: "Expired" }
];

export default function Opportunities() {
    const user = getCurrentUser();
    const [items, setItems] = useState([]);
    const [bookmarks, setBookmarks] = useState([]);
    const [applications, setApplications] = useState([]);
    const [keyword, setKeyword] = useState("");
    const [type, setType] = useState("ALL");
    const [skill, setSkill] = useState("");
    const [deadline, setDeadline] = useState("ALL");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [busyId, setBusyId] = useState(null);

    const load = async () => {
        setLoading(true);
        setError("");
        try {
            const params = {
                keyword: keyword.trim() || undefined,
                type: type === "ALL" ? undefined : type,
                skill: skill.trim() || undefined,
                deadline: deadline === "ALL" ? undefined : deadline
            };
            const [opps, saved, tracked] = await Promise.all([
                opportunityApi.list(params),
                bookmarkApi.listByUser(user.id),
                applicationApi.listByUser(user.id)
            ]);
            setItems(opps.data);
            setBookmarks(saved.data);
            setApplications(tracked.data);
        } catch (err) {
            setError(getApiError(err, "Unable to load opportunities. Please make sure the backend is running."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [type, deadline]);

    const bookmarkedIds = useMemo(
        () => new Set(bookmarks.map((item) => item.opportunity?.id)),
        [bookmarks]
    );
    const appliedIds = useMemo(
        () => new Set(applications.map((item) => item.opportunity?.id)),
        [applications]
    );

    const onSearch = (event) => {
        event.preventDefault();
        load();
    };

    const onBookmark = async (opportunity) => {
        setBusyId(opportunity.id);
        try {
            const response = await bookmarkApi.create(user.id, opportunity.id);
            setBookmarks((current) => [...current, response.data]);
        } catch (err) {
            setError(getApiError(err, "Unable to bookmark this opportunity."));
        } finally {
            setBusyId(null);
        }
    };

    const onApply = async (opportunity) => {
        setBusyId(opportunity.id);
        try {
            const response = await applicationApi.create(user.id, opportunity.id, "INTERESTED");
            setApplications((current) => [...current, response.data]);
        } catch (err) {
            setError(getApiError(err, "Unable to track this opportunity."));
        } finally {
            setBusyId(null);
        }
    };

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>Opportunities</h1>
                    <p>Search and filter internships, workshops, hackathons, certifications, and competitions.</p>
                </div>
            </div>

            <form className="filters" onSubmit={onSearch}>
                <input
                    value={keyword}
                    onChange={(e) => setKeyword(e.target.value)}
                    placeholder="Search title, organization, or skill"
                />
                <select value={type} onChange={(e) => setType(e.target.value)}>
                    {TYPES.map((item) => (
                        <option key={item} value={item}>{item === "ALL" ? "All types" : item.charAt(0) + item.slice(1).toLowerCase()}</option>
                    ))}
                </select>
                <input
                    value={skill}
                    onChange={(e) => setSkill(e.target.value)}
                    placeholder="Filter by skill (e.g. Java)"
                />
                <select value={deadline} onChange={(e) => setDeadline(e.target.value)}>
                    {DEADLINES.map((item) => (
                        <option key={item.value} value={item.value}>{item.label}</option>
                    ))}
                </select>
            </form>
            <button className="btn" type="button" onClick={load}>Apply filters</button>

            {error && <div className="alert error" style={{ marginTop: 16 }}>{error}</div>}

            {loading ? (
                <div style={{ marginTop: 20 }}><LoadingSpinner label="Loading opportunities..." /></div>
            ) : items.length === 0 ? (
                <div style={{ marginTop: 20 }}>
                    <EmptyState title="No opportunities found." message="Try a different search or filter combination." />
                </div>
            ) : (
                <div className="opportunity-grid" style={{ marginTop: 20 }}>
                    {items.map((opportunity) => (
                        <OpportunityCard
                            key={opportunity.id}
                            opportunity={opportunity}
                            onBookmark={onBookmark}
                            onApply={onApply}
                            bookmarked={bookmarkedIds.has(opportunity.id)}
                            applied={appliedIds.has(opportunity.id)}
                            bookmarking={busyId === opportunity.id}
                            applying={busyId === opportunity.id}
                        />
                    ))}
                </div>
            )}
        </div>
    );
}
