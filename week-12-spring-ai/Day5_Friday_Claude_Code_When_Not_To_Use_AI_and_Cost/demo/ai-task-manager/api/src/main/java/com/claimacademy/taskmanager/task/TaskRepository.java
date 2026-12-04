package com.claimacademy.taskmanager.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Open tasks first, then HIGH → MEDIUM → LOW, then by due date (tasks with no due date last).
     * Priority is stored as a string, so sorting it directly would be alphabetical (HIGH, LOW, MEDIUM):
     * the CASE gives each value a rank instead. Adding a Priority value? Give it a WHEN here
     * (TaskRepositoryQueryTest fails until you do).
     */
    @Query("""
            SELECT t FROM Task t
            ORDER BY t.completed ASC,
                     CASE t.priority
                         WHEN com.claimacademy.taskmanager.task.Priority.HIGH THEN 0
                         WHEN com.claimacademy.taskmanager.task.Priority.MEDIUM THEN 1
                         WHEN com.claimacademy.taskmanager.task.Priority.LOW THEN 2
                         ELSE 3
                     END,
                     t.dueDate ASC NULLS LAST
            """)
    List<Task> findAllSorted();
}
