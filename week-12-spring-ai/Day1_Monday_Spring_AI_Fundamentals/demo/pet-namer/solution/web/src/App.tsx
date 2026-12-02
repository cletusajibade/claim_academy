import { useState } from 'react';
import type { FormEvent } from 'react';
import { suggestNames } from './api';
import type { PetName } from './types';

export default function App() {
  const [description, setDescription] = useState('');
  const [names, setNames] = useState<PetName[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();

    // Check in the browser first: don't spend a request on an empty box
    if (!description.trim()) {
      setError('Describe your pet first.');
      return;
    }

    setLoading(true);
    setError(null);
    setNames([]);
    try {
      const result = await suggestNames(description.trim());
      setNames(result.names);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="container">
      <h1>🐾 Pet Namer</h1>
      <p className="muted">Describe your pet and the AI suggests three names.</p>

      <form onSubmit={handleSubmit}>
        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="e.g. a lazy orange cat who loves cardboard boxes"
          maxLength={200}
          rows={3}
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Thinking…' : '✨ Suggest names'}
        </button>
      </form>

      {error && <p className="error">{error}</p>}

      {names.length > 0 && (
        <>
          <ul className="names">
            {names.map((n) => (
              <li key={n.name}>
                <strong>{n.name}</strong>
                <span>{n.meaning}</span>
              </li>
            ))}
          </ul>
          <p className="muted small">AI-generated — the meanings may not be accurate.</p>
        </>
      )}
    </main>
  );
}
