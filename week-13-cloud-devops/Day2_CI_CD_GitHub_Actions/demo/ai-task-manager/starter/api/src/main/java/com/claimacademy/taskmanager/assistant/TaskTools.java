package com.claimacademy.taskmanager.assistant;

import com.claimacademy.taskmanager.task.TaskPatchRequest;
import com.claimacademy.taskmanager.task.TaskRequest;
import com.claimacademy.taskmanager.task.TaskResponse;
import com.claimacademy.taskmanager.task.TaskService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * The assistant's TOOLS. Each one calls the SAME TaskService the REST controller uses,
 * so business rules live in one place.
 *
 * Least privilege: list, create, complete. No delete and no edit: a confused or manipulated
 * model cannot destroy data. Every argument is checked here: model output is untrusted input.
 */
@Component
public class TaskTools {

    private final TaskService taskService;

    public TaskTools(TaskService taskService) {
        this.taskService = taskService;
    }

    @Tool(description = "List the user's tasks with their id, title, due date and whether they are done.")
    public List<TaskInfo> listTasks(
            @ToolParam(description = "Which tasks: 'open', 'done' or 'all'. Default 'all'.", required = false)
            String status) {
        String filter = status == null ? "all" : status.strip().toLowerCase();
        return taskService.findAll().stream()
                .filter(t -> switch (filter) {
                    case "open" -> !t.completed();
                    case "done" -> t.completed();
                    default -> true;
                })
                .map(TaskInfo::from)
                .toList();
    }

    @Tool(description = "Create a new task. Only call this when the user clearly asks to create a task.")
    public TaskInfo createTask(
            @ToolParam(description = "Short title, at most 100 characters") String title,
            @ToolParam(description = "Optional details, at most 500 characters", required = false) String description,
            @ToolParam(description = "Optional due date as YYYY-MM-DD", required = false) String dueDate) {
        if (title == null || title.isBlank() || title.strip().length() > 100) {
            throw new IllegalArgumentException("The title must be 1 to 100 characters.");
        }
        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("The description must be at most 500 characters.");
        }
        TaskResponse created = taskService.create(new TaskRequest(title.strip(), blankToNull(description), parseDate(dueDate)));
        return TaskInfo.from(created);
    }

    @Tool(description = "Mark one task as done. Use the id from listTasks.")
    public TaskInfo completeTask(@ToolParam(description = "The task id") Long id) {
        // TaskService throws ResourceNotFoundException for a wrong id; its message goes back to the model
        return TaskInfo.from(taskService.patchCompleted(id, new TaskPatchRequest(true)));
    }

    @Tool(description = "Today's date as YYYY-MM-DD. Use it to understand words like 'tomorrow' or 'next Friday'.")
    public String today() {
        return LocalDate.now().toString();
    }

    private static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("The due date must look like 2026-12-31.");
        }
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }

    /** What the model sees: only the fields it needs (fewer tokens than TaskResponse). */
    public record TaskInfo(Long id, String title, LocalDate dueDate, boolean done) {
        static TaskInfo from(TaskResponse t) {
            return new TaskInfo(t.id(), t.title(), t.dueDate(), t.completed());
        }
    }
}
