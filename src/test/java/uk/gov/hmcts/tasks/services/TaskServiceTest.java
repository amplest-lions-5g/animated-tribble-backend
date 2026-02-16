package uk.gov.hmcts.tasks.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskStatus;
import uk.gov.hmcts.tasks.repository.TaskRepository;

import org.springframework.dao.DataAccessResourceFailureException;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository);
    }

    @Test
    void getAllTasksShouldReturnAllTasks() {
        Task task1 = new Task(1L, "Complete security training", "Mandatory training", TaskStatus.COMPLETED, LocalDateTime.of(2026, 1, 15, 9, 30));
        Task task2 = new Task(2L, "Submit performance review", "Q1 review", TaskStatus.PENDING, LocalDateTime.of(2026, 2, 10, 16, 45));

        when(taskRepository.findAll()).thenReturn(List.of(task1, task2));

        List<Task> result = taskService.getAllTasks();

        assertThat(result)
            .hasSize(2)
            .extracting(Task::getTitle, Task::getStatus)
            .containsExactly(
                tuple("Complete security training", TaskStatus.COMPLETED),
                tuple("Submit performance review", TaskStatus.PENDING)
            );
    }

    @Test
    void getAllTasksShouldReturnEmptyListWhenNoTasks() {
        when(taskRepository.findAll()).thenReturn(List.of());

        List<Task> result = taskService.getAllTasks();

        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void getAllTasksShouldThrowWhenDatabaseUnavailable() {
        when(taskRepository.findAll()).thenThrow(new DataAccessResourceFailureException("Unable to connect to database"));

        assertThatThrownBy(() -> taskService.getAllTasks())
            .isInstanceOf(DataAccessResourceFailureException.class)
            .hasMessageContaining("Unable to connect to database");
    }
}
