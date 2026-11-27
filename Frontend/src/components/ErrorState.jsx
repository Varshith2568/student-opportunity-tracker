export default function ErrorState({ title = "Something went wrong", message, onRetry }) {
    return (
        <div className="error-state">
            <h3>{title}</h3>
            <p className="muted">{message}</p>
            {onRetry && (
                <button className="btn" type="button" onClick={onRetry} style={{ marginTop: 16 }}>
                    Try again
                </button>
            )}
        </div>
    );
}
