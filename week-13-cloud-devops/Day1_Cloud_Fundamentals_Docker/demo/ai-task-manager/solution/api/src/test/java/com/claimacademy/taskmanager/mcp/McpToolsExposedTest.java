package com.claimacademy.taskmanager.mcp;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/** What do MCP clients get? Exactly the assistant's tools: nothing that deletes or edits. */
@SpringBootTest
@Import(FakeAiConfig.class)
class McpToolsExposedTest {

    @Autowired
    private ToolCallbackProvider taskToolsForMcp;

    @Test
    void publishesOnlyTheSafeTaskTools() {
        var names = Arrays.stream(taskToolsForMcp.getToolCallbacks())
                .map(t -> t.getToolDefinition().name())
                .toList();

        assertThat(names).containsExactlyInAnyOrder("listTasks", "createTask", "completeTask", "today");
    }
}
