import { formatType } from "../utils/dates";

const STATUS_LABELS = {
    INTERESTED: "Interested",
    APPLIED: "Applied",
    SHORTLISTED: "Shortlisted",
    COMPLETED: "Completed"
};

export default function StatusBadge({ value, kind = "status" }) {
    if (!value) {
        return null;
    }

    const label = kind === "type" ? formatType(value) : (STATUS_LABELS[value] || value);
    const className = kind === "type" ? `badge type-${value.toLowerCase()}` : `badge status-${value.toLowerCase()}`;

    return <span className={className}>{label}</span>;
}
