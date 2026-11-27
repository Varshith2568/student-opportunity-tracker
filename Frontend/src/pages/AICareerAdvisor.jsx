
import { useState } from "react";
import { aiApi, getApiError } from "../services/api";
import { getCurrentUser } from "../utils/auth";

export default function AICareerAdvisor() {
    const [question, setQuestion] = useState("");
    const [answer, setAnswer] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const user = getCurrentUser();

    async function askAI(event) {
        event.preventDefault();

        if (!question.trim() || loading) return;

        setLoading(true);
        setAnswer("");
        setError("");

        try {
                const response = await aiApi.chat(
                question.trim(),
                user.id
            );
            setAnswer(response.data.answer);
        } catch (err) {
            setError(
                getApiError(err, "Unable to get an AI response.")
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <main className="page-container">
            <h1>AI Career Advisor</h1>
            <p>
                Ask Gemini for help with internships,
                skills, and career preparation.
            </p>

            <form onSubmit={askAI}>
                <label htmlFor="ai-question">
                    Your question
                </label>

                <textarea
                    id="ai-question"
                    value={question}
                    onChange={(event) =>
                        setQuestion(event.target.value)
                    }
                    placeholder="How can I prepare for a Java internship?"
                    maxLength={2000}
                    required
                    rows={5}
                    style={{ width: "100%", marginTop: 12 }}
                />

                <button
                    type="submit"
                    disabled={loading || !question.trim()}
                >
                    {loading ? "Gemini is thinking..." : "Ask Gemini"}
                </button>
            </form>

            {error && (
                <p role="alert">{error}</p>
            )}

            {answer && (
                <section
                    aria-live="polite"
                    style={{ marginTop: 24 }}
                >
                    <h2>Gemini's answer</h2>
                    <p style={{ whiteSpace: "pre-wrap" }}>
                        {answer}
                    </p>
                </section>
            )}
        </main>
    );
}
