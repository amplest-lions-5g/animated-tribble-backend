package uk.gov.hmcts.tasks.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskStatus;

import java.time.LocalDateTime;

import static org.springframework.http.ResponseEntity.ok;

@RestController
public class CaseController {

    @GetMapping(value = "/get-example-case", produces = "application/json")
    public ResponseEntity<Task> getExampleCase() {
        return ok(new Task(1L, "Task Title",
                                  "Task Description", TaskStatus.PENDING, LocalDateTime.now()
        ));
    }
}
