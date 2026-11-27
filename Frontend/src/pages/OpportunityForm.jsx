import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import LoadingSpinner from "../components/LoadingSpinner";
import { getApiError, opportunityApi } from "../services/api";

const EMPTY = {
    title: "",
    organization: "",
    description: "",
    type: "INTERNSHIP",
    skills: "",
    deadline: "",
    applicationLink: ""
};

export default function OpportunityForm() {
    const { id } = useParams();
    const isEdit = Boolean(id);
    const navigate = useNavigate();
    const [form, setForm] = useState(EMPTY);
    const [loading, setLoading] = useState(isEdit);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    useEffect(() => {
        if (!isEdit) {
            return;
        }
        const load = async () => {
            try {
                const response = await opportunityApi.getById(id);
                setForm({
                    title: response.data.title || "",
                    organization: response.data.organization || "",
                    description: response.data.description || "",
                    type: response.data.type || "INTERNSHIP",
                    skills: response.data.skills || "",
                    deadline: response.data.deadline || "",
                    applicationLink: response.data.applicationLink || ""
                });
            } catch (err) {
                setError(getApiError(err, "Unable to load opportunity."));
            } finally {
                setLoading(false);
            }
        };
        load();
    }, [id, isEdit]);

    const update = (field, value) => {
        setForm((current) => ({ ...current, [field]: value }));
    };

    const submit = async (event) => {
        event.preventDefault();
        setError("");
        setMessage("");

        if (!form.title.trim() || !form.organization.trim() || !form.type || !form.deadline) {
            setError("Title, organization, type, and deadline are required.");
            return;
        }

        setSaving(true);
        try {
            if (isEdit) {
                await opportunityApi.update(id, form);
                setMessage("Opportunity updated.");
            } else {
                await opportunityApi.create(form);
                setMessage("Opportunity added.");
            }
            setTimeout(() => navigate("/admin"), 600);
        } catch (err) {
            setError(getApiError(err, "Unable to save opportunity."));
        } finally {
            setSaving(false);
        }
    };

    if (loading) {
        return <div className="page"><LoadingSpinner label="Loading form..." /></div>;
    }

    return (
        <div className="page">
            <div className="hero">
                <div>
                    <h1>{isEdit ? "Edit Opportunity" : "Add Opportunity"}</h1>
                    <p>Keep listing details complete so students can decide quickly.</p>
                </div>
            </div>

            <form className="form-card form-grid" onSubmit={submit}>
                {error && <div className="alert error">{error}</div>}
                {message && <div className="alert success">{message}</div>}

                <label>
                    Title
                    <input value={form.title} onChange={(e) => update("title", e.target.value)} required />
                </label>
                <label>
                    Organization
                    <input value={form.organization} onChange={(e) => update("organization", e.target.value)} required />
                </label>
                <label>
                    Description
                    <textarea rows="5" value={form.description} onChange={(e) => update("description", e.target.value)} />
                </label>
                <label>
                    Type
                    <select value={form.type} onChange={(e) => update("type", e.target.value)}>
                        <option value="INTERNSHIP">Internship</option>
                        <option value="WORKSHOP">Workshop</option>
                        <option value="HACKATHON">Hackathon</option>
                        <option value="CERTIFICATION">Certification</option>
                        <option value="COMPETITION">Competition</option>
                    </select>
                </label>
                <label>
                    Skills
                    <input value={form.skills} onChange={(e) => update("skills", e.target.value)} placeholder="Java, Spring Boot, React" />
                </label>
                <label>
                    Deadline
                    <input type="date" value={form.deadline} onChange={(e) => update("deadline", e.target.value)} required />
                </label>
                <label>
                    Application Link
                    <input value={form.applicationLink} onChange={(e) => update("applicationLink", e.target.value)} placeholder="https://" />
                </label>
                <button className="btn" type="submit" disabled={saving}>
                    {saving ? "Saving..." : isEdit ? "Save changes" : "Create opportunity"}
                </button>
            </form>
        </div>
    );
}
