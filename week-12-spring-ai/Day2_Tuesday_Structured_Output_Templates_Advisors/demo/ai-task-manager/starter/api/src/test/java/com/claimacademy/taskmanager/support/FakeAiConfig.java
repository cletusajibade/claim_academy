package com.claimacademy.taskmanager.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** @Import(FakeAiConfig.class) in a @SpringBootTest: the app's ChatClient talks to FakeChatModel. */
@TestConfiguration
public class FakeAiConfig {

    @Bean
    @Primary            // wins over the real AnthropicChatModel when ChatClient.Builder is created
    public FakeChatModel fakeChatModel() {
        return new FakeChatModel();
    }
}
