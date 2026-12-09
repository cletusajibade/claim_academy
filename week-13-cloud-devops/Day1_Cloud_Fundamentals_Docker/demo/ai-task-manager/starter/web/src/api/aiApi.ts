import { api } from './client';
import type {
  AssistantReply,
  AssistantRequest,
  HelpAnswer,
  ImproveRequest,
  ImproveResponse,
  SuggestRequest,
  SuggestResponse,
  UsageReport,
} from '../types/ai';

/**
 * The browser calls OUR Spring Boot API, never api.anthropic.com.
 * There is no API key anywhere in this front end — and there must never be one.
 */
export const aiApi = {
  async suggest(request: SuggestRequest): Promise<SuggestResponse> {
    // AI calls are slower than normal calls: give them a longer timeout than the default 10s
    const { data } = await api.post<SuggestResponse>('/tasks/suggest', request, { timeout: 45_000 });
    return data;
  },

  /** Non-streaming: wait for the whole answer. */
  async improve(request: ImproveRequest): Promise<ImproveResponse> {
    const { data } = await api.post<ImproveResponse>('/tasks/improve', request, { timeout: 45_000 });
    return data;
  },

  /** Week 12: one chat message to the assistant. Tools can make it slower: longer timeout. */
  async assistant(request: AssistantRequest): Promise<AssistantReply> {
    const { data } = await api.post<AssistantReply>('/assistant', request, { timeout: 60_000 });
    return data;
  },

  /** Week 12: forget a conversation on the server. */
  async endConversation(sessionId: string): Promise<void> {
    await api.delete(`/assistant/${sessionId}`);
  },

  /** Week 12 Day 4: ask the team handbook (RAG). */
  async askHandbook(question: string): Promise<HelpAnswer> {
    const { data } = await api.post<HelpAnswer>('/help', { question }, { timeout: 45_000 });
    return data;
  },

  /** Week 11 Day 5: what have the AI features cost so far? */
  async usage(): Promise<UsageReport> {
    const { data } = await api.get<UsageReport>('/ai/usage');
    return data;
  },
};

export interface StreamHandlers {
  onDelta: (text: string) => void;
  onDone: (result: ImproveResponse) => void;
  onError: (message: string) => void;
}

/**
 * Streaming with Server-Sent Events over a POST.
 * EventSource only does GET, so we use fetch and read the body piece by piece.
 * Each event looks like:  event:delta\ndata:{"text":"Book a"}\n\n
 */
export async function streamImprove(request: ImproveRequest, handlers: StreamHandlers): Promise<void> {
  const response = await fetch(`${import.meta.env.VITE_API_URL}/tasks/improve/stream`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
    body: JSON.stringify(request),
  });

  if (!response.ok || !response.body) {
    // 400 (validation) and 429 (our rate limit) come back as normal JSON errors
    const body = await response.json().catch(() => null);
    handlers.onError(body?.message ?? `Request failed with status ${response.status}`);
    return;
  }

  const reader = response.body.pipeThrough(new TextDecoderStream()).getReader();
  let buffer = '';
  for (;;) {
    const { value, done } = await reader.read();
    if (done) break;
    buffer += value.replace(/\r\n/g, '\n');

    // A blank line ends one event; keep any unfinished event in the buffer
    let end = buffer.indexOf('\n\n');
    while (end >= 0) {
      handleEvent(buffer.slice(0, end), handlers);
      buffer = buffer.slice(end + 2);
      end = buffer.indexOf('\n\n');
    }
  }
}

function handleEvent(raw: string, handlers: StreamHandlers) {
  let name = 'message';
  const dataLines: string[] = [];
  for (const line of raw.split('\n')) {
    if (line.startsWith('event:')) name = line.slice(6).trim();
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trimStart());
  }
  if (dataLines.length === 0) return;
  const data = JSON.parse(dataLines.join('\n'));

  if (name === 'delta') handlers.onDelta(data.text);
  else if (name === 'done') handlers.onDone(data as ImproveResponse);
  else if (name === 'error') handlers.onError(data.message);
}
