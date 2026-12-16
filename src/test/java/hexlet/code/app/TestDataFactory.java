package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

public class TestDataFactory {

  private final MockMvc mockMvc;

  public TestDataFactory(MockMvc mockMvc) {
    this.mockMvc = mockMvc;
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
