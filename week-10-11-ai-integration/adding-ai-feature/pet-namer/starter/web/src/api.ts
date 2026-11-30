import type { NameResponse } from './types';

/**
 * Calls OUR Spring Boot API — never api.anthropic.com.
 * There is no API key in the frontend, and there must never be one.
 */
export async function suggestNames(description: string): Promise<NameResponse> {
  // TODO D: POST { description } as JSON to `${import.meta.env.VITE_API_URL}/names`
  //   - if !response.ok: read the JSON body and throw new Error(body.message)
  //   - otherwise return the parsed JSON
  throw new Error('TODO: not written yet: ' + description);
}
