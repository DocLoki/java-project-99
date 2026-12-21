package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.UserRequest;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

public class TestDataFactory {

  private final MockMvc mockMvc;
  private final ObjectMapper objectMapper;

  public TestDataFactory(MockMvc mockMvc, ObjectMapper objectMapper) {
    this.mockMvc = mockMvc;
    this.objectMapper = objectMapper;
  }

  public Number createGeneratedUser(String token) throws Exception {
    return createUser(ModelGenerator.userRequest(), token);
  }

  public Number createUser(String email, String token) throws Exception {
    return createUser(ModelGenerator.userRequest(email), token);
  }

  public Number createUser(UserRequest request, String token) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/users")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  public Number createLabel(String token) throws Exception {
    return createLabel(ModelGenerator.labelRequest(), token);
  }

  public Number createLabel(String token, String name) throws Exception {
    return createLabel(ModelGenerator.labelRequest(name), token);
  }

  public Number createLabel(LabelRequest request, String token) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/labels")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  public TaskFixture createGeneratedTask(
      String token, String status, Number assigneeId, Number labelId) throws Exception {

    TaskRequest request =
        ModelGenerator.taskRequest(status, assigneeId.longValue(), List.of(labelId.longValue()));

    Number id = createTask(request, token);

    return new TaskFixture(id, request.title());
  }

  public Number createTask(
      String token, String title, String status, Number assigneeId, Number labelId)
      throws Exception {

    TaskRequest request =
        ModelGenerator.taskRequest(
            title, status, assigneeId.longValue(), List.of(labelId.longValue()));

    return createTask(request, token);
  }

  public Number createTask(TaskRequest request, String token) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/tasks")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  public record TaskFixture(Number id, String title) {}
}
