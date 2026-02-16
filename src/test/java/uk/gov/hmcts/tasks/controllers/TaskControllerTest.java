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
import uk.gov.hmcts.tasks.models.TaskStatus;
import uk.gov.hmcts.tasks.services.TaskService;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
