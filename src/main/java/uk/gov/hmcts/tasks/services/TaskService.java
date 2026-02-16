package uk.gov.hmcts.tasks.services;

import org.springframework.stereotype.Service;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskStatus;
import uk.gov.hmcts.tasks.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        taskRepository.findAll().forEach(tasks::add);
        return tasks;
    }

    public Task createTask(Task task) {
        throw new UnsupportedOperationException("Task creation is not implemented yet");
    }
}
