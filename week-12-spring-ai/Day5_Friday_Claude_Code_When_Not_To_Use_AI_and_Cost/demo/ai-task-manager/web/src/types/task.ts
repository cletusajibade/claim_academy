// Mirrors Priority.java
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH';

export const PRIORITIES: Priority[] = ['HIGH', 'MEDIUM', 'LOW'];

// Mirrors TaskResponse.java
export interface Task {
  id: number;
  title: string;
  description: string | null;
  dueDate: string | null; // "2026-11-20" — LocalDate serializes as ISO string
  completed: boolean;
  priority: Priority;
  createdAt: string;
}

// Mirrors TaskRequest.java
export interface TaskRequest {
  title: string;
  description?: string;
  dueDate?: string | null;
  priority?: Priority; // left out → MEDIUM
}

// Mirrors ApiError.java
export interface ApiError {
  status: number;
  message: string;
  fieldErrors: Record<string, string>;
  timestamp: string;
}
