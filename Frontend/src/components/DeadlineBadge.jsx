import { deadlineLabel, deadlineStatus, urgencyClass } from "../utils/dates";

export default function DeadlineBadge({ deadline }) {
    return (
        <span className={`deadline-pill ${urgencyClass(deadline)}`}>
            {deadlineLabel(deadline)}
        </span>
    );
}

export function DeadlineStatusBadge({ deadline }) {
    const status = deadlineStatus(deadline);
    const className = status.toLowerCase().replaceAll(" ", "-");
    return <span className={`badge status-${className}`}>{status}</span>;
}
