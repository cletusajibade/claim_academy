import { useState } from 'react';
import { aiApi, streamImprove } from '../api/aiApi';
import type { ImproveResponse } from '../types/ai';
import { getErrorMessage } from '../utils/errors';

interface Props {
  description: string;
  onAccept: (improved: string) => void;
}

/**
 * "Improve my task description": show the AI version NEXT TO the original.
 * The user decides — AI suggests, people choose.
 */
export default function ImprovePanel({ description, onAccept }: Props) {
  const [useStreaming, setUseStreaming] = useState(true);
  const [loading, setLoading] = useState(false);
  const [streamedText, setStreamedText] = useState('');
  const [result, setResult] = useState<ImproveResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  function reset() {
    setResult(null);
    setStreamedText('');
    setError(null);
  }

  async function handleImprove() {
    reset();
    // Fast feedback in the browser; the server checks again (blank, > 500 characters)
    if (!description.trim()) {
      setError('Write a description first, then ask the AI to improve it.');
      return;
    }
    if (description.length > 500) {
      setError('Description must be at most 500 characters.');
      return;
    }
    setLoading(true);
    try {
      if (useStreaming) {
        await streamImprove({ description }, {
          onDelta: (text) => setStreamedText((prev) => prev + text),
          onDone: (final) => setResult(final),               // validated by the server
          onError: (message) => {
            setStreamedText('');                              // never keep a half answer that failed validation
            setError(message);
          },
        });
      } else {
        setResult(await aiApi.improve({ description }));
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  function accept() {
    if (result) onAccept(result.improved);
    reset();
  }

  const aiText = result?.improved ?? streamedText;

  return (
    <div className="ai-box">
      <div className="row">
        <button type="button" className="ai" onClick={handleImprove} disabled={loading}>
          {loading ? 'Improving…' : '✨ Improve my description'}
        </button>
        <label className="muted" style={{ fontWeight: 400 }}>
          <input type="checkbox" checked={useStreaming} onChange={(e) => setUseStreaming(e.target.checked)} /> Stream the answer
        </label>
      </div>

      {loading && !streamedText && <p className="muted"><span className="spinner" /> Waiting for the AI…</p>}
      {error && <div className="banner" style={{ marginTop: 10 }}>{error}</div>}

      {aiText && (
        <div className="compare">
          <div>
            <h4>Yours</h4>
            <p>{result?.original ?? description}</p>
          </div>
          <div>
            <h4>AI suggestion {loading && <span className="muted">(writing…)</span>}</h4>
            <p>{aiText}</p>
          </div>
        </div>
      )}

      {result && (
        <>
          {result.redacted && (
            <p className="ai-note">🔒 Personal details (email, phone, card numbers) were removed before sending to the AI.</p>
          )}
          <div className="row">
            <button type="button" onClick={accept}>Use AI version</button>
            <button type="button" className="secondary" onClick={reset}>Keep mine</button>
          </div>
          <p className="ai-note">AI-generated — read it before you use it.</p>
        </>
      )}
    </div>
  );
}
