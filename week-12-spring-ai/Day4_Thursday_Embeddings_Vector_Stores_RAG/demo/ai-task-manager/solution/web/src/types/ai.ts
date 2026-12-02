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

// Mirrors AssistantController.AssistantRequest / AssistantReply (Week 12 Wednesday)
export interface AssistantRequest {
  sessionId: string;
  message: string;
}

export interface AssistantReply {
  reply: string;
}

// Mirrors HelpController.HelpQuestion / HelpService.HelpAnswer (Week 12 Thursday)
export interface HelpAnswer {
  answer: string;
  sources: string[];
}
