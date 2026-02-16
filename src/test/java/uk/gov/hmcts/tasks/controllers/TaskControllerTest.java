package uk.gov.hmcts.tasks.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.gov.hmcts.tasks.models.Task;
import uk.gov.hmcts.tasks.models.TaskNotFoundException;
import uk.gov.hmcts.tasks.models.TaskStatus;
import uk.gov.hmcts.tasks.services.TaskService;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getAllTasksShouldReturn200WithTasks() throws Exception {
        Task task1 = new Task(1L, "Complete security training", "Mandatory training", TaskStatus.COMPLETED, LocalDateTime.of(2026, 1, 15, 9, 30));
        Task task2 = new Task(2L, "Submit performance review", "Q1 review", TaskStatus.PENDING, LocalDateTime.of(2026, 2, 10, 16, 45));

        when(taskService.getAllTasks()).thenReturn(List.of(task1, task2));

        var result = mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andReturn();

        assertThat(result.getResponse().getContentAsString())
            .contains("Complete security training")
            .contains("COMPLETED")
            .contains("Submit performance review")
            .contains("PENDING");

        mockMvc.perform(get("/tasks"))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Complete security training"))
            .andExpect(jsonPath("$[0].description").value("Mandatory training"))
            .andExpect(jsonPath("$[0].status").value("COMPLETED"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].title").value("Submit performance review"))
            .andExpect(jsonPath("$[1].status").value("PENDING"));
    }

    @Test
    void getAllTasksShouldReturn200WithEmptyList() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of());

        var result = mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.length()").value(0))
            .andReturn();

        assertThat(result.getResponse().getContentAsString()).isEqualTo("[]");
    }

    @Test
    void getAllTasksShouldReturn500WhenDatabaseConnectionFails() throws Exception {
        when(taskService.getAllTasks()).thenThrow(new DataAccessResourceFailureException("Unable to connect to database"));

        var result = mockMvc.perform(get("/tasks"))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("DATABASE_ERROR"))
            .andExpect(jsonPath("$.message").value("A database error occurred"))
            .andReturn();

        assertThat(result.getResponse().getContentAsString())
            .contains("DATABASE_ERROR")
            .contains("A database error occurred");
    }

    @Test
    void getAllTasksShouldReturn500WhenDataMappingFails() throws Exception {
        when(taskService.getAllTasks()).thenThrow(new JpaSystemException(new RuntimeException("Error mapping entity")));

        var result = mockMvc.perform(get("/tasks"))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("DATABASE_ERROR"))
            .andExpect(jsonPath("$.message").value("A database error occurred"))
            .andReturn();

        assertThat(result.getResponse().getContentAsString())
            .contains("DATABASE_ERROR")
            .contains("A database error occurred");
    }

    @Test
    void getTaskByIdShouldReturn200WithTask() throws Exception {
        Task task = new Task(1L, "Test task", "Description", TaskStatus.PENDING, LocalDateTime.of(2026, 3, 1, 12, 0));
        when(taskService.getTaskById(1L)).thenReturn(task);

        mockMvc.perform(get("/task/{id}", 1L))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Test task"))
            .andExpect(jsonPath("$.description").value("Description"))
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getTaskByIdShouldReturn404WhenTaskDoesNotExist() throws Exception {
        when(taskService.getTaskById(999L)).thenThrow(new TaskNotFoundException(999L));

        mockMvc.perform(get("/task/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("TASK_NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }

    @Test
    void createTaskShouldReturn201WithCreatedTask() throws Exception {
        final Long taskId = 123L;
        final String taskTitle = "New Task";
        final String taskDescription = "Task description";
        final TaskStatus taskStatus = TaskStatus.PENDING;
        final LocalDateTime taskDueDate = LocalDateTime.of(2026, 3, 1, 12, 0);

        final Task responseTask = new Task(taskId, taskTitle, taskDescription, taskStatus, taskDueDate);

        when(taskService.createTask(any(Task.class)))
            .thenReturn(responseTask);

        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "%s",
                        "description": "%s",
                        "status": "%s",
                        "dueDate": "%s"
                    }
                    """.formatted(taskTitle, taskDescription, taskStatus, taskDueDate)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(taskId))
            .andExpect(jsonPath("$.title").value(taskTitle))
            .andExpect(jsonPath("$.description").value(taskDescription))
            .andExpect(jsonPath("$.status").value(taskStatus.name()));
    }

    @Test
    void createTaskShouldReturn201WithCreatedTaskNoDescription() throws Exception {
        final Long taskId = 123L;
        final String taskTitle = "New Task";
        final String taskDescription = null;
        final TaskStatus taskStatus = TaskStatus.PENDING;
        final LocalDateTime taskDueDate = LocalDateTime.of(2026, 3, 1, 12, 0);

        final Task responseTask = new Task(taskId, taskTitle, taskDescription, taskStatus, taskDueDate);

        when(taskService.createTask(any(Task.class)))
            .thenReturn(responseTask);

        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "%s",
                        "status": "%s",
                        "dueDate": "%s"
                    }
                    """.formatted(taskTitle, taskStatus, taskDueDate)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(taskId))
            .andExpect(jsonPath("$.title").value(taskTitle))
            .andExpect(jsonPath("$.status").value(taskStatus.name()));
    }

    @Test
    void createTaskShouldReturn400WhenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "",
                        "description": "Some description",
                        "status": "PENDING",
                        "dueDate": "2026-03-01T12:00:00"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("title: Title is required"));
    }

    @Test
    void createTaskShouldReturn400WhenTitleIsMissing() throws Exception {
        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "description": "Some description",
                        "status": "PENDING",
                        "dueDate": "2026-03-01T12:00:00"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("title: Title is required"));
    }

    @Test
    void createTaskShouldReturn400WhenStatusIsMissing() throws Exception {
        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "New Task",
                        "description": "Some description",
                        "dueDate": "2026-03-01T12:00:00"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("status: Status is required"));
    }

    @Test
    void createTaskShouldReturn400WhenDueDateIsMissing() throws Exception {
        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "New Task",
                        "description": "Some description",
                        "status": "PENDING"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("dueDate: Due date is required"));
    }

    @Test
    void createTaskShouldReturn400WhenMultipleFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "description": "Some description"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        var result = mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "description": "Some description"
                    }
                    """))
            .andReturn();

        assertThat(result.getResponse().getContentAsString())
            .contains("VALIDATION_ERROR")
            .contains("title: Title is required")
            .contains("status: Status is required")
            .contains("dueDate: Due date is required");
    }

    @Test
    void updateTaskShouldReturn200WithUpdatedTask() throws Exception {
        Task updatedTask = new Task(1L, "Updated title", "Updated desc", TaskStatus.IN_PROGRESS, LocalDateTime.of(2026, 4, 1, 12, 0));

        when(taskService.updateTask(eq(1L), any(Task.class))).thenReturn(updatedTask);

        mockMvc.perform(put("/task/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Updated title",
                        "description": "Updated desc",
                        "status": "IN_PROGRESS",
                        "dueDate": "2026-04-01T12:00:00"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Updated title"))
            .andExpect(jsonPath("$.description").value("Updated desc"))
            .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void updateTaskShouldReturn404WhenTaskDoesNotExist() throws Exception {
        when(taskService.updateTask(eq(999L), any(Task.class)))
            .thenThrow(new TaskNotFoundException(999L));

        mockMvc.perform(put("/task/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Some title",
                        "description": "Some desc",
                        "status": "PENDING",
                        "dueDate": "2026-03-01T12:00:00"
                    }
                    """))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("TASK_NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }

    @Test
    void updateTaskShouldReturn400WhenValidationFails() throws Exception {
        mockMvc.perform(put("/task/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "",
                        "status": "PENDING",
                        "dueDate": "2026-03-01T12:00:00"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("title: Title is required"));
    }

    @Test
    void deleteTaskShouldReturn204WhenTaskExists() throws Exception {
        doNothing().when(taskService).deleteTask(1L);

        mockMvc.perform(delete("/task/{id}", 1L))
            .andExpect(status().isNoContent());
    }

    @Test
    void deleteTaskShouldReturn404WhenTaskDoesNotExist() throws Exception {
        doThrow(new TaskNotFoundException(999L))
            .when(taskService).deleteTask(999L);

        mockMvc.perform(delete("/task/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").value("TASK_NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }
}