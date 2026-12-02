package com.claimacademy.shelter;

import org.springframework.ai.tool.execution.ToolCallResultConverter;

import java.lang.reflect.Type;

/**
 * By default a tool's result is turned into JSON (a String becomes "with quotes").
 * For a returnDirect tool the result IS the reply, so we send plain text instead.
 */
public class PlainTextResultConverter implements ToolCallResultConverter {

    @Override
    public String convert(Object result, Type returnType) {
        return String.valueOf(result);
    }
}
