// Mirrors SuggestRequest.java / SuggestResponse.java
export interface SuggestRequest {
  title: string;
  description?: string;
}

export interface SuggestResponse {
  subtasks: string[];
}

// Mirrors ImproveRequest.java / ImproveResponse.java
export interface ImproveRequest {
  description: string;
}

export interface ImproveResponse {
  original: string;
  improved: string;
  redacted: boolean;
}

// Mirrors UsageTracker.UsageReport (Friday)
export interface UsageReport {
  calls: number;
  cacheHits: number;
  inputTokens: number;
  outputTokens: number;
  estimatedCostUsd: number;
}
