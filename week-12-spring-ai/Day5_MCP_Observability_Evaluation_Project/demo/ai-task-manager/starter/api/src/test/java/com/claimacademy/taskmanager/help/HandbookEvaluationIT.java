package com.claimacademy.taskmanager.help;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * EVALUATION: a test with the REAL model. "Is this answer relevant to the question and supported
 * by the retrieved handbook chunks?" is judged by... another model call (LLM-as-a-judge).
 *
 * Costs tokens and is not 100% repeatable, so it is NOT part of `mvn test`:
 *   ANTHROPIC_API_KEY=sk-ant-... mvn test -Dtest=HandbookEvaluationIT
 * Run it before you change a prompt, the chunk size, the threshold or the model.
 */
@SpringBootTest(properties = {
        "spring.ai.model.chat=anthropic",              // the real models, not the test fakes
        "spring.ai.model.embedding=transformers",
        "app.ai.max-calls-per-minute=1000"})
@EnabledIfEnvironmentVariable(named = "ANTHROPIC_API_KEY", matches = ".+")
class HandbookEvaluationIT {

    @Autowired
    private HelpService helpService;

    @Autowired
    private ChatClient.Builder judgeBuilder;

    @ParameterizedTest
    @ValueSource(strings = {
            "How many vacation days do I get per year?",
            "How much can I spend on meals per day when I travel?",
            "How fast must the on-call engineer answer a page?",
            "When is a task done?"})
    void answersAreRelevantAndGroundedInTheHandbook(String question) {
        HelpService.Result result = helpService.answerWithContext(question);

        // >> TODO D: judge the answer with new RelevancyEvaluator(judgeBuilder).evaluate(
        //    new EvaluationRequest(question, result.documents(), result.answer()))
        EvaluationResponse verdict = null;

        assertThat(result.documents()).as("RAG found handbook chunks").isNotEmpty();
        assertThat(verdict.isPass()).as("judge says relevant: " + result.answer()).isTrue();
    }

    @Test
    void questionsOutsideTheHandbookGetNoMadeUpAnswer() {
        HelpService.Result result = helpService.answerWithContext("What is the office wifi password?");

        assertThat(result.documents()).isEmpty();
        assertThat(result.answer().toLowerCase()).containsAnyOf("can't", "cannot", "not able", "don't know", "unable");
    }
}
