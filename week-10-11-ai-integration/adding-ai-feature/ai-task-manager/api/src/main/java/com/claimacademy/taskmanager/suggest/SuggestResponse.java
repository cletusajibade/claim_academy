package com.claimacademy.taskmanager.suggest;

import java.util.List;

/** What the React app receives: exactly three subtasks, already validated. */
public record SuggestResponse(List<String> subtasks) {
}
