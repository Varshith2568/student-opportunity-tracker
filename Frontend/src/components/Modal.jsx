export default function Modal({ open, title, children, onClose }) {
    if (!open) {
        return null;
    }

    return (
        <div className="modal-backdrop" onClick={onClose} role="presentation">
            <div className="modal" onClick={(event) => event.stopPropagation()} role="dialog" aria-modal="true">
                {title && <h3>{title}</h3>}
                {children}
            </div>
        </div>
    );
}
