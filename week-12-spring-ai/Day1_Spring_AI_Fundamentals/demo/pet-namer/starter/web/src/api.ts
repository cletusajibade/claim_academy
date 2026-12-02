import type { NameResponse } from './types';

/**
 * Calls OUR Spring Boot API — never api.anthropic.com.
 * There is no API key in the frontend, and there must never be one.
 */
export async function suggestNames(description: string): Promise<NameResponse> {
  const response = await fetch(`${import.meta.env.VITE_API_URL}/names`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ description }),
  });

  if (!response.ok) {
    // Our API always sends {"message": "..."} on errors
    const body = await response.json().catch(() => null);
    throw new Error(body?.message ?? `Something went wrong (status ${response.status})`);
  }
  return response.json();
}
