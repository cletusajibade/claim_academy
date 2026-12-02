package com.claimacademy.taskmanager.safety;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Removes obvious personal data BEFORE text leaves our server.
 * Rule of thumb: don't send Claude anything it doesn't need to do the job.
 * Regexes catch the easy cases only — real systems add a proper PII detection service.
 */
@Component
public class PiiRedactor {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern CARD = Pattern.compile("\\b(?:\\d[ -]?){13,16}\\b");
    private static final Pattern SSN = Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b");
    private static final Pattern PHONE = Pattern.compile("(?:\\+?1[ .-]?)?\\(?\\d{3}\\)?[ .-]?\\d{3}[ .-]?\\d{4}\\b");

    public Result redact(String text) {
        if (text == null || text.isEmpty()) {
            return new Result(text, false);
        }
        // Order matters: cards and SSNs before phone numbers, which would match parts of them
        String clean = EMAIL.matcher(text).replaceAll("[EMAIL]");
        clean = CARD.matcher(clean).replaceAll("[CARD]");
        clean = SSN.matcher(clean).replaceAll("[SSN]");
        clean = PHONE.matcher(clean).replaceAll("[PHONE]");
        return new Result(clean, !clean.equals(text));
    }

    public record Result(String text, boolean changed) {
    }
}
