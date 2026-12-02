package com.claimacademy.hello;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Week 12, Day 1: the smallest Spring AI app.
 *
 * Compare with Week 11's HelloClaude.java: there we built the JSON, the HTTP request and the parsing by hand.
 * Here the spring-ai-starter-model-anthropic dependency + three lines in application.properties do all of that.
 */
@SpringBootApplication
public class HelloSpringAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HelloSpringAiApplication.class, args);
    }
}
