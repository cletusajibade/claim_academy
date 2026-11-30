// TODO D: uncomment this import when you write suggest()
// import { api } from './client';
import type { SuggestRequest, SuggestResponse } from '../types/ai';

/**
 * The browser calls OUR Spring Boot API, never api.anthropic.com.
 * There is no API key anywhere in this front end — and there must never be one.
 */
export const aiApi = {
  async suggest(request: SuggestRequest): Promise<SuggestResponse> {
    // TODO D — POST the request to '/tasks/suggest' with the shared axios `api`
    //   - AI calls are slow: pass { timeout: 45_000 } as the third argument
    //   - return the response data (typed as SuggestResponse)
    throw new Error('TODO D: not written yet: ' + request.title);
  },
};
