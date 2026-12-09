package com.claimacademy.taskmanager.safety;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

/** Runs before every AI endpoint. Too many calls → 429 + Retry-After, and Claude is never called. */
public class AiRateLimitInterceptor implements HandlerInterceptor {

    private final AiRateLimiter limiter;

    public AiRateLimitInterceptor(AiRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;                                   // let CORS preflight through
        }
        long waitSeconds = limiter.tryAcquire(request.getRemoteAddr()); // per user id once you have login
        if (waitSeconds == 0) {
            return true;
        }
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(waitSeconds));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"status":429,"message":"You're using the AI features a lot. Try again in %d seconds.","fieldErrors":{}}
                """.formatted(waitSeconds).strip());
        return false;
    }
}
