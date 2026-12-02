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

// Mirrors UsageTracker.UsageReport (Week 11 Day 5)
export interface UsageReport {
  calls: number;
  cacheHits: number;
  inputTokens: number;
  outputTokens: number;
  estimatedCostUsd: number;
}

// Mirrors AssistantController.AssistantRequest / AssistantReply (Week 12 Day 3)
export interface AssistantRequest {
  sessionId: string;
  message: string;
}

export interface AssistantReply {
  reply: string;
}

// Mirrors HelpController.HelpQuestion / HelpService.HelpAnswer (Week 12 Day 4)
export interface HelpAnswer {
  answer: string;
  sources: string[];
}
