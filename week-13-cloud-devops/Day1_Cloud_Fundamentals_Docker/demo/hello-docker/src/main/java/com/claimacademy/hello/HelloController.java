package com.claimacademy.hello;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
public class HelloController {

    private final VisitRepository visits;
    private final String greeting;

    // app.greeting comes from application.properties, which reads the GREETING environment variable
    public HelloController(VisitRepository visits, @Value("${app.greeting}") String greeting) {
        this.visits = visits;
        this.greeting = greeting;
    }

    // GET /api/hello → {"greeting": "...", "host": "...", "visits": 3, "database": "PostgreSQL"}
    @GetMapping("/api/hello")
    public Hello hello() throws UnknownHostException {
        visits.save(new Visit());
        return new Hello(
                greeting,
                InetAddress.getLocalHost().getHostName(),   // in Docker: the container id
                visits.count(),
                database());
    }

    private String database() {
        return System.getenv().getOrDefault("DB_URL", "").contains("postgresql") ? "PostgreSQL" : "H2 (in memory)";
    }

    public record Hello(String greeting, String host, long visits, String database) {
    }
}
