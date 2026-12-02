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

    // >> TODO A: make this a tool the model can call.
    //    1. @Tool(description = ...) that says WHEN to use it (only when the user clearly asks)
    //    2. @ToolParam(description = ...) on each parameter; description and dueDate are optional
    //    3. check the title (1-100 chars) and description (max 500): throw IllegalArgumentException
    //    4. create it with taskService.create(new TaskRequest(...)) and return TaskInfo.from(...)
    //       (helpers below: parseDate(dueDate), blankToNull(description))
    public TaskInfo createTask(String title, String description, String dueDate) {
        throw new UnsupportedOperationException("TODO A");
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
