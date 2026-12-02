import { useState } from 'react';
import { aiApi } from '../api/aiApi';
import { getErrorMessage } from '../utils/errors';

interface Props {
  title: string;
  description: string;
  onUse: (subtask: string) => Promise<void>;
}

/** Step 3: "Get AI Suggestions" button + the three states: loading, error, data. */
export default function SuggestionPanel({ title, description, onUse }: Props) {
  const [subtasks, setSubtasks] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [added, setAdded] = useState<string[]>([]);

  async function handleSuggest() {
    // Step 4 (front end): don't spend a request on an empty title
    if (!title.trim()) {
      setError('Type a task title first, then ask for suggestions.');
      return;
    }
    setLoading(true);
    setError(null);
    setSubtasks([]);
    setAdded([]);
    try {
      const result = await aiApi.suggest({ title: title.trim(), description: description.trim() || undefined });
      setSubtasks(result.subtasks);
    } catch (err) {
      setError(getErrorMessage(err)); // the backend already turned AI failures into friendly messages
    } finally {
      setLoading(false);
    }
  }

  async function handleUse(subtask: string) {
    await onUse(subtask);
    setAdded((prev) => [...prev, subtask]);
  }

  return (
    <div className="ai-box">
      <button type="button" className="ai" onClick={handleSuggest} disabled={loading}>
        {loading ? 'Thinking…' : '✨ Get AI Suggestions'}
      </button>

      {loading && <p className="muted"><span className="spinner" /> Asking the AI for three subtasks…</p>}
      {error && (
        <div className="banner" style={{ marginTop: 10 }}>
          {error}{' '}
          <button type="button" className="secondary" onClick={handleSuggest}>Try again</button>
        </div>
      )}

      {subtasks.length > 0 && (
        <>
          <ol>
            {subtasks.map((s) => (
              <li key={s}>
                {s}{' '}
                <button type="button" className="secondary" disabled={added.includes(s)} onClick={() => handleUse(s)}>
                  {added.includes(s) ? 'Added ✓' : '+ Add as task'}
                </button>
              </li>
            ))}
          </ol>
          <p className="ai-note">AI-generated — check each suggestion before you add it.</p>
        </>
      )}
    </div>
  );
}
