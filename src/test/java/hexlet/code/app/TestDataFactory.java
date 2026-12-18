package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.LabelRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

public class TestDataFactory {

  private final MockMvc mockMvc;
  private final ObjectMapper objectMapper;

  public TestDataFactory(MockMvc mockMvc) {
    this.mockMvc = mockMvc;
    this.objectMapper = new ObjectMapper();
  }

  public Number createUser(String email, String token) throws Exception {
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
                            "password": "password123"
                        }
                        """
                            .formatted(email)))
            .andExpect(status().isCreated())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  public Number createLabel(String token, String name) throws Exception {
    LabelRequest request = new LabelRequest(name);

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

  public Number createTask(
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
}
