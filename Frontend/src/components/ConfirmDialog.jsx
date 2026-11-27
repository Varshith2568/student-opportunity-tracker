import Modal from "./Modal";

export default function ConfirmDialog({
    open,
    title,
    message,
    confirmLabel = "Delete",
    cancelLabel = "Cancel",
    onConfirm,
    onCancel
}) {
    return (
        <Modal open={open} title={title} onClose={onCancel}>
            <p className="muted">{message}</p>
            <div className="modal-actions">
                <button className="btn ghost" type="button" onClick={onCancel}>{cancelLabel}</button>
                <button className="btn danger" type="button" onClick={onConfirm}>{confirmLabel}</button>
            </div>
        </Modal>
    );
}
