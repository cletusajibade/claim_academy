import { api } from './client';
import type { SuggestRequest, SuggestResponse } from '../types/ai';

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
};
