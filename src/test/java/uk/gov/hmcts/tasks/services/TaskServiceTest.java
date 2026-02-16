package uk.gov.hmcts.tasks.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskNotFoundException;
import uk.gov.hmcts.tasks.models.TaskStatus;
import uk.gov.hmcts.tasks.repository.TaskRepository;

import org.springframework.dao.DataAccessResourceFailureException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.verify;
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

    @Test
    void createTaskShouldSaveAndReturnTask() {
        Task task = new Task(null, "New task", "Description", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));
        Task savedTask = new Task(1L, "New task", "Description", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));

        when(taskRepository.save(task)).thenReturn(savedTask);

        Task result = taskService.createTask(task);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New task");
        assertThat(result.getDescription()).isEqualTo("Description");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void getTaskByIdShouldReturnTaskWhenFound() {
        Task task = new Task(1L, "Test task", "Description", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Test task");
    }

    @Test
    void getTaskByIdShouldThrowWhenNotFound() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(999L))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("Task not found with id: 999");
    }

    @Test
    void updateTaskShouldUpdateAndReturnTask() {
        Task existingTask = new Task(1L, "Old title", "Old desc", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));
        Task updatedTask = new Task(1L, "New title", "New desc", TaskStatus.IN_PROGRESS, LocalDateTime.of(2026, 4, 1, 12, 0));
        Task inputTask = new Task(null, "New title", "New desc", TaskStatus.IN_PROGRESS, LocalDateTime.of(2026, 4, 1, 12, 0));

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(existingTask)).thenReturn(updatedTask);

        Task result = taskService.updateTask(1L, inputTask);

        assertThat(result.getTitle()).isEqualTo("New title");
        assertThat(result.getDescription()).isEqualTo("New desc");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void updateTaskShouldThrowWhenTaskDoesNotExist() {
        Task inputTask = new Task(null, "Title", "Desc", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(999L, inputTask))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("Task not found with id: 999");
    }

    @Test
    void deleteTaskShouldDeleteWhenTaskExists() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository).deleteById(1L);
    }

    @Test
    void deleteTaskShouldThrowWhenTaskDoesNotExist() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(999L))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("Task not found with id: 999");
    }
}
