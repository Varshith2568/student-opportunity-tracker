import { Link } from "react-router-dom";
import DeadlineBadge from "./DeadlineBadge";
import StatusBadge from "./StatusBadge";
import TypeBadge from "./TypeBadge";
import { formatDate, urgencyClass } from "../utils/dates";

export default function OpportunityCard({
    opportunity,
    onBookmark,
    onRemoveBookmark,
    bookmarked,
    status,
    bookmarking
}) {
    return (
        <article className={`opportunity-card ${urgencyClass(opportunity.deadline) === "expired" ? "is-expired" : ""}`}>
            <div className="card-top">
                <TypeBadge value={opportunity.type} />
                {onBookmark && (
                    <button
                        type="button"
                        className="bookmark-toggle"
                        onClick={() => (bookmarked ? onRemoveBookmark?.(opportunity) : onBookmark(opportunity))}
                        disabled={bookmarking}
                        aria-label={bookmarked ? "Remove bookmark" : "Bookmark"}
                    >
                        {bookmarked ? "🔖" : "📑"}
                    </button>
                )}
            </div>

            <h3>{opportunity.title}</h3>
            <p className="org">{opportunity.organization}</p>
            <p className="desc">{opportunity.description}</p>

            {opportunity.skills && (
                <div className="skill-row">
                    {opportunity.skills.split(",").map((skill) => (
                        <span key={skill} className="skill-chip">{skill.trim()}</span>
                    ))}
                </div>
            )}

            <p className="meta">Deadline · {formatDate(opportunity.deadline)}</p>
            <DeadlineBadge deadline={opportunity.deadline} />
            {status && (
                <div style={{ marginTop: 10 }}>
                    <StatusBadge value={status} />
                </div>
            )}

            <div className="card-actions">
                <Link className="btn secondary" to={`/opportunities/${opportunity.id}`}>
                    View Details
                </Link>
            </div>
        </article>
    );
}
