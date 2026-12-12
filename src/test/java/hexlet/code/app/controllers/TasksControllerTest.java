package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.services.JwtService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class TasksControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Test
  void taskCrudLifecycle() throws Exception {
    String token = jwtService.generateToken("test@example.com");

    String requestBody =
        """
        {
            "index": 12,
            "title": "Test task",
            "content": "Test content",
            "status": "draft"
        }
        """;

    MvcResult result =
        mockMvc
            .perform(
                post("/api/tasks")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.index").value(12))
            .andExpect(jsonPath("$.title").value("Test task"))
            .andExpect(jsonPath("$.content").value("Test content"))
            .andExpect(jsonPath("$.status").value("draft"))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(get("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.title").value("Test task"));

    mockMvc
        .perform(get("/api/tasks").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

    String updateBody =
        """
        {
            "title": "Updated task",
            "content": "Updated content"
        }
        """;

    mockMvc
        .perform(
            put("/api/tasks/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Updated task"))
        .andExpect(jsonPath("$.content").value("Updated content"))
        .andExpect(jsonPath("$.status").value("draft"))
        .andExpect(jsonPath("$.index").value(12));

    mockMvc
        .perform(delete("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(get("/api/tasks/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void filteringTasksByAllParameters() throws Exception {
    String token = jwtService.generateToken("test@example.com");
    String marker = UUID.randomUUID().toString();

    Number firstUserId = createUser(token);
    Number secondUserId = createUser(token);
    Number firstLabelId = createLabel(token, "feature-" + marker);
    Number secondLabelId = createLabel(token, "bug-" + marker);

    Number firstTaskId =
        createTask(token, "Create report " + marker, "draft", firstUserId, firstLabelId);

    Number secondTaskId =
        createTask(token, "Fix report " + marker, "to_be_fixed", secondUserId, secondLabelId);

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("titleCont", "Create report " + marker))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTaskId + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTaskId + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("assigneeId", firstUserId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTaskId + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTaskId + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("status", "to_be_fixed"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + secondTaskId + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + firstTaskId + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("labelId", firstLabelId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTaskId + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTaskId + ")]").doesNotExist());

    mockMvc
        .perform(
            get("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .param("titleCont", "Create report " + marker)
                .param("assigneeId", firstUserId.toString())
                .param("status", "draft")
                .param("labelId", firstLabelId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + firstTaskId + ")]").exists())
        .andExpect(jsonPath("$[?(@.id == " + secondTaskId + ")]").doesNotExist());
  }

  private Number createUser(String token) throws Exception {
    String email = "filter-" + UUID.randomUUID() + "@example.com";

    MvcResult result =
        mockMvc
            .perform(
                post("/api/users")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "email": "%s",
                            "password": "password"
                        }
                        """
                            .formatted(email)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  private Number createLabel(String token, String name) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/labels")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "name": "%s"
                        }
                        """
                            .formatted(name)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  private Number createTask(
      String token, String title, String status, Number assigneeId, Number labelId)
      throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/tasks")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "title": "%s",
                            "status": "%s",
                            "assignee_id": %d,
                            "labels": [%d]
                        }
                        """
                            .formatted(title, status, assigneeId.longValue(), labelId.longValue())))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  @Test
  void gettingTasksWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc
        .perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "title": "Test task",
                        "status": "draft"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void updatingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc
        .perform(
            put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "title": "Updated task"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void deletingTaskWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(delete("/api/tasks/1")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingTaskWithoutTitleReturnsBadRequest() throws Exception {
    String token = jwtService.generateToken("test@example.com");

    mockMvc
        .perform(
            post("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "status": "draft"
                    }
                    """))
        .andExpect(status().isBadRequest());
  }
}
