export function daysUntil(deadline) {
    if (!deadline) {
        return null;
    }
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const date = new Date(`${deadline}T00:00:00`);
    return Math.round((date.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
}

export function deadlineLabel(deadline) {
    const days = daysUntil(deadline);
    if (days === null) {
        return "No deadline";
    }
    if (days < 0) {
        return "Expired";
    }
    if (days === 0) {
        return "Due today";
    }
    if (days === 1) {
        return "1 day left";
    }
    return `${days} days left`;
}

export function urgencyClass(deadline) {
    const days = daysUntil(deadline);
    if (days === null) {
        return "neutral";
    }
    if (days < 0) {
        return "expired";
    }
    if (days === 0) {
        return "urgent";
    }
    if (days <= 3) {
        return "urgent";
    }
    if (days <= 7) {
        return "soon";
    }
    return "ok";
}

export function deadlineStatus(deadline) {
    const days = daysUntil(deadline);
    if (days === null) {
        return "ACTIVE";
    }
    if (days < 0) {
        return "EXPIRED";
    }
    if (days === 0) {
        return "DUE TODAY";
    }
    if (days <= 7) {
        return "CLOSING SOON";
    }
    return "ACTIVE";
}

export function formatDate(deadline) {
    if (!deadline) {
        return "—";
    }
    return new Date(`${deadline}T00:00:00`).toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric"
    });
}

export function formatDateTime(value) {
    if (!value) {
        return "—";
    }
    return new Date(value).toLocaleString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

export function formatType(type) {
    if (!type) {
        return "";
    }
    return type.charAt(0) + type.slice(1).toLowerCase();
}
