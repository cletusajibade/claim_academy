package com.claimacademy.taskmanager.task;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Query;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskRepositoryQueryTest {

    /** A new Priority value without a WHEN branch would silently sort with the ELSE bucket. */
    @Test
    void everyPriorityHasItsOwnSortRank() throws Exception {
        String query = TaskRepository.class.getMethod("findAllSorted").getAnnotation(Query.class).value();
        for (Priority p : Priority.values()) {
            assertTrue(query.contains("Priority." + p.name() + " THEN"),
                    "findAllSorted has no WHEN branch for Priority." + p.name());
        }
    }
}
