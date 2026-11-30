// Mirrors SuggestRequest.java / SuggestResponse.java
export interface SuggestRequest {
  title: string;
  description?: string;
}

export interface SuggestResponse {
  subtasks: string[];
}
