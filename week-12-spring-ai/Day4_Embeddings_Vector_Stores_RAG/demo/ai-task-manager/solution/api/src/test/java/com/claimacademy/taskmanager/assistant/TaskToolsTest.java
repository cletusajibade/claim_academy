package com.claimacademy.taskmanager.assistant;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tools are plain methods: call them directly, against the real service and H2. No model needed. */
@SpringBootTest
@Import(FakeAiConfig.class)
@Transactional          // every test is rolled back
class TaskToolsTest {

    @Autowired
    private TaskTools tools;

    @Test
    void listFiltersByStatus() {
        int all = tools.listTasks("all").size();
        int open = tools.listTasks("open").size();
        int done = tools.listTasks("done").size();

        assertThat(open + done).isEqualTo(all);
        assertThat(tools.listTasks(null)).hasSize(all);      // the parameter is optional
    }

    @Test
    void createsATaskWithADueDate() {
        var created = tools.createTask("Buy milk", null, "2030-01-15");

        assertThat(created.id()).isNotNull();
        assertThat(created.dueDate()).isEqualTo(LocalDate.of(2030, 1, 15));
        assertThat(tools.listTasks("open")).extracting(TaskTools.TaskInfo::title).contains("Buy milk");
    }

    @Test
    void rejectsBadArgumentsFromTheModel() {
        assertThatThrownBy(() -> tools.createTask(" ", null, null)).hasMessageContaining("1 to 100");
        assertThatThrownBy(() -> tools.createTask("x".repeat(101), null, null)).hasMessageContaining("1 to 100");
        assertThatThrownBy(() -> tools.createTask("Pay rent", null, "next friday")).hasMessageContaining("2026-12-31");
    }

    @Test
    void completesATask() {
        var created = tools.createTask("Water plants", null, null);

        assertThat(tools.completeTask(created.id()).done()).isTrue();
        assertThatThrownBy(() -> tools.completeTask(999_999L)).hasMessageContaining("not found");
    }
}
