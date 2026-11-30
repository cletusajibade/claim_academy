package com.claimacademy.petnamer;

/** Claude answered, but not in a shape we can use. */
public class AiAnswerException extends RuntimeException {

    public AiAnswerException(String message) {
        super(message);
    }
}
