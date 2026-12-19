package hexlet.code.app;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import hexlet.code.app.services.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class TaskStatusesControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Autowired private ObjectMapper objectMapper;

  private String token;

  @BeforeEach
  void setUp() {
    token = jwtService.generateToken("test@example.com");
  }

  @Test
  void taskStatusCrudLifecycle() throws Exception {
    TaskStatusRequest request = ModelGenerator.taskStatusRequest();

    MvcResult result =
        mockMvc
            .perform(
                post("/api/task_statuses")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value(request.name()))
            .andExpect(jsonPath("$.slug").value(request.slug()))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(
            get("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(request.name()))
        .andExpect(jsonPath("$.slug").value(request.slug()));

    mockMvc
        .perform(get("/api/task_statuses").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(request.name())))
        .andExpect(content().string(containsString(request.slug())));

    TaskStatusUpdateRequest updateRequest = ModelGenerator.taskStatusNameUpdateRequest();

    mockMvc
        .perform(
            put("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(updateRequest.name()))
        .andExpect(jsonPath("$.slug").value(request.slug()));

    mockMvc
        .perform(
            delete("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(
            get("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void creatingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    TaskStatusRequest request = ModelGenerator.taskStatusRequest();

    mockMvc
        .perform(
            post("/api/task_statuses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void updatingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    TaskStatusUpdateRequest request = ModelGenerator.taskStatusNameUpdateRequest();

    mockMvc
        .perform(
            put("/api/task_statuses/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void deletingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(delete("/api/task_statuses/1")).andExpect(status().isUnauthorized());
  }

  @Test
  void invalidStatusDataReturnsBadRequest() throws Exception {
    TaskStatusRequest emptyNameRequest =
        ModelGenerator.taskStatusRequest("", "valid-" + ModelGenerator.uniqueValue());

    mockMvc
        .perform(
            post("/api/task_statuses")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyNameRequest)))
        .andExpect(status().isBadRequest());

    TaskStatusRequest emptySlugRequest =
        ModelGenerator.taskStatusRequest("Valid name " + ModelGenerator.uniqueValue(), "");

    mockMvc
        .perform(
            post("/api/task_statuses")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptySlugRequest)))
        .andExpect(status().isBadRequest());
  }
}
