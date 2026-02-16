package uk.gov.hmcts.tasks.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@RestController
public class TaskController {

    @GetMapping(value = "/tasks", produces = "application/json")
    public ResponseEntity<List<Task>> getAllTasks() {
        Task task = new Task(1L, "Complete annual security training",
                "Finish the mandatory information security and GDPR awareness modules",
                TaskStatus.COMPLETED, LocalDateTime.of(2026, 1, 15, 9, 30));
        return ok(List.of(task));
    }
}
