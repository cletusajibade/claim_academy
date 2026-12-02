package com.claimacademy.taskmanager.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * @Import(FakeAiConfig.class) in every @SpringBootTest: no AI call leaves the test.
 * - FakeChatModel replaces Claude.
 * - FakeEmbeddingModel replaces the local ONNX model, so tests don't download it (Thursday).
 */
@TestConfiguration
public class FakeAiConfig {

    @Bean
    @Primary            // wins over the real AnthropicChatModel when ChatClient.Builder is created
    public FakeChatModel fakeChatModel() {
        return new FakeChatModel();
    }

    @Bean
    @Primary            // the transformers auto-configuration backs off when an EmbeddingModel exists
    public FakeEmbeddingModel fakeEmbeddingModel() {
        return new FakeEmbeddingModel();
    }
}
