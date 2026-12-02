import { useState } from 'react';
import type { FormEvent } from 'react';
import { aiApi } from '../api/aiApi';
import { getErrorMessage } from '../utils/errors';

interface Props {
  /** The assistant can create or complete tasks: the list must reload after each answer. */
  onTasksChanged: () => void;
}

interface ChatLine {
  role: 'user' | 'assistant';
  text: string;
}

const EXAMPLES = ['What is still open?', 'Add "Renew passport" due next Friday', 'Mark the CORS task as done'];

/**
 * Week 12: chat with an assistant that uses TOOLS on your tasks.
 * The sessionId tells the server which conversation (memory) this message belongs to.
 */
export default function AssistantPanel({ onTasksChanged }: Props) {
  const [sessionId, setSessionId] = useState(() => crypto.randomUUID());
  const [lines, setLines] = useState<ChatLine[]>([]);
  const [message, setMessage] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function send(text: string) {
    const trimmed = text.trim();
    if (!trimmed || sending) return;
    setLines((prev) => [...prev, { role: 'user', text: trimmed }]);
    setMessage('');
    setSending(true);
    setError(null);
    try {
      // >> TODO E: call aiApi.assistant({ sessionId, message: trimmed }) and add the reply
      //    to the chat as an 'assistant' line (setLines, like the 'user' line above)

      onTasksChanged(); // the assistant may have created or completed tasks: reload the list
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSending(false);
    }
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    send(message);
  }

  async function newConversation() {
    await aiApi.endConversation(sessionId).catch(() => undefined); // forgetting is best effort
    setSessionId(crypto.randomUUID());
    setLines([]);
    setError(null);
  }

  return (
    <section className="card">
      <div className="row" style={{ justifyContent: 'space-between' }}>
        <h2 style={{ margin: 0 }}>🤖 Assistant</h2>
        <button type="button" className="secondary" onClick={newConversation} disabled={sending}>
          New conversation
        </button>
      </div>

      <div className="chat">
        {lines.length === 0 && (
          <div className="row">
            {EXAMPLES.map((example) => (
              <button key={example} type="button" className="secondary" onClick={() => send(example)}>
                {example}
              </button>
            ))}
          </div>
        )}
        {lines.map((line, i) => (
          <p key={i} className={`bubble ${line.role}`}>{line.text}</p>
        ))}
        {sending && <p className="muted"><span className="spinner" /> The assistant is working…</p>}
      </div>

      {error && <div className="banner">{error}</div>}

      <form className="row" onSubmit={handleSubmit}>
        <input
          style={{ flex: 1 }}
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          placeholder="Ask about your tasks, or ask me to add or complete one"
          maxLength={1000}
          disabled={sending}
        />
        <button type="submit" className="ai" disabled={sending || !message.trim()}>Send</button>
      </form>
      <p className="ai-note">AI assistant: it can list, create and complete tasks. It cannot delete or edit them.</p>
    </section>
  );
}
