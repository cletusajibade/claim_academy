package com.claimacademy.hello;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.Instant;

/** One row per call to /api/hello: proves the data lives in the DATABASE, not in the container. */
@Entity
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant at = Instant.now();

    public Long getId() {
        return id;
    }

    public Instant getAt() {
        return at;
    }
}
