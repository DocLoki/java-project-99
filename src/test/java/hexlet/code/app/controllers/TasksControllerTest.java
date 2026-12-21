package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskUpdateRequest;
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
class TasksControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Autowired private ObjectMapper objectMapper;

  private String token;

  private TestDataFactory factory;

  @BeforeEach
  void setUp() {
    token = jwtService.generateToken("test@example.com");
    factory = new TestDataFactory(mockMvc, objectMapper);
  }

  @Test
  void taskCrudLifecycle() throws Exception {
    TaskRequest request = ModelGenerator.taskRequest();

    MvcResult result =
        mockMvc
            .perform(
                post("/api/tasks")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.index").value(request.index()))
            .andExpect(jsonPath("$.title").value(request.title()))
            .andExpect(jsonPath("$.content").value(request.content()))
            .andExpect(jsonPath("$.status").value(request.status()))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(get("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.title").value(request.title()));

    mockMvc
        .perform(get("/api/tasks").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

    TaskUpdateRequest updateRequest = ModelGenerator.taskUpdateRequest();

    mockMvc
        .perform(
            put("/api/tasks/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value(updateRequest.title()))
        .andExpect(jsonPath("$.content").value(updateRequest.content()))
        .andExpect(jsonPath("$.status").value(request.status()))
        .andExpect(jsonPath("$.index").value(request.index()));

    mockMvc
        .perform(delete("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(get("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void filteringTasksByAllParameters() throws Exception {
    Number firstUserId = factory.createGeneratedUser(token);
    Number secondUserId = factory.createGeneratedUser(token);

    Number firstLabelId = factory.createLabel(token);
    Number secondLabelId = factory.createLabel(token);

    TestDataFactory.TaskFixture firstTask =
        factory.createGeneratedTask(token, "draft", firstUserId, firstLabelId);

    TestDataFactory.TaskFixture secondTask =
        factory.createGeneratedTask(token, "to_be_fixed", secondUserId, secondLabelId);

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("titleCont", firstTask.title()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTask.id() + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTask.id() + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("assigneeId", firstUserId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTask.id() + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTask.id() + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("status", "to_be_fixed"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + secondTask.id() + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + firstTask.id() + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("labelId", firstLabelId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTask.id() + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTask.id() + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("titleCont", firstTask.title())
                .param("assigneeId", firstUserId.toString())
                .param("status", "draft")
                .param("labelId", firstLabelId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTask.id() + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTask.id() + ")]").doesNotExist());
  }

  @Test
  void gettingTasksWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    TaskRequest request = ModelGenerator.taskRequest();

    mockMvc
        .perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void updatingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    TaskUpdateRequest request = ModelGenerator.taskUpdateRequest();

    mockMvc
        .perform(
            put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void deletingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(delete("/api/tasks/1")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingTaskWithoutTitleReturnsBadRequest() throws Exception {
    TaskRequest request = ModelGenerator.taskRequestWithoutTitle();

    mockMvc
        .perform(
            post("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }
}
