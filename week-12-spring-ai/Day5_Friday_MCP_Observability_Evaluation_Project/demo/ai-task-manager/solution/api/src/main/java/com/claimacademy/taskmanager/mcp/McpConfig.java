package com.claimacademy.taskmanager.mcp;

import com.claimacademy.taskmanager.assistant.TaskTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP SERVER: the same TaskTools our assistant uses (Wednesday) are published to OTHER AI apps.
 * spring-ai-starter-mcp-server-webmvc finds every ToolCallbackProvider bean and serves its tools
 * at http://localhost:8080/mcp.
 *
 *   claude mcp add --transport http task-manager http://localhost:8080/mcp
 *
 * Security: this endpoint has no login yet. Fine on your laptop; before deploying, protect it
 * (Spring Security / OAuth2) exactly like any other API that can change data.
 */
@Configuration
public class McpConfig {

    @Bean
    public ToolCallbackProvider taskToolsForMcp(TaskTools taskTools) {
        return MethodToolCallbackProvider.builder().toolObjects(taskTools).build();
    }
}
