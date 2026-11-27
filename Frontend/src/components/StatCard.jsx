export default function StatCard({ label, value, tone = "blue", icon }) {
    return (
        <article className={`stat-card tone-${tone}`}>
            <div className="stat-card-top">
                <p>{label}</p>
                {icon && <span className="stat-icon" aria-hidden="true">{icon}</span>}
            </div>
            <h2>{value ?? 0}</h2>
        </article>
    );
}
