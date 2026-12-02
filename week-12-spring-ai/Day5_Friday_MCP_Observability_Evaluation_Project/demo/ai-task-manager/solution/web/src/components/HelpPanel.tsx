import { useState } from 'react';
import type { FormEvent } from 'react';
import { aiApi } from '../api/aiApi';
import type { HelpAnswer } from '../types/ai';
import { getErrorMessage } from '../utils/errors';

/**
 * Week 12 Thursday: questions about the TEAM HANDBOOK, answered with RAG.
 * Showing the sources lets the user check the answer in the original document.
 */
export default function HelpPanel() {
  const [question, setQuestion] = useState('');
  const [result, setResult] = useState<HelpAnswer | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!question.trim()) {
      setError('Type a question first.');
      return;
    }
    setLoading(true);
    setError(null);
    setResult(null);
    try {
      setResult(await aiApi.askHandbook(question.trim()));
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="card">
      <h2 style={{ marginTop: 0 }}>📘 Ask the team handbook</h2>
      <form className="row" onSubmit={handleSubmit}>
        <input
          style={{ flex: 1 }}
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="e.g. How many vacation days do I get?"
          maxLength={300}
        />
        <button type="submit" className="ai" disabled={loading}>{loading ? 'Searching…' : 'Ask'}</button>
      </form>

      {loading && <p className="muted"><span className="spinner" /> Finding the right pages…</p>}
      {error && <div className="banner" style={{ marginTop: 10 }}>{error}</div>}

      {result && (
        <div className="ai-box">
          <p style={{ marginTop: 0 }}>{result.answer}</p>
          {result.sources.length > 0 ? (
            <p className="ai-note">
              Sources:{' '}
              {result.sources.map((s) => <span key={s} className="badge" style={{ marginRight: 6 }}>{s}</span>)}
            </p>
          ) : (
            <p className="ai-note">No handbook page matched this question.</p>
          )}
        </div>
      )}
    </section>
  );
}
