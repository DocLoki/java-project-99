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
class TaskStatusesControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Test
  void taskStatusCrudLifecycle() throws Exception {
    String token = jwtService.generateToken("test@example.com");
    String name = "TestStatus-" + UUID.randomUUID();
    String slug = "test-status-" + UUID.randomUUID();

    // Create status
    MvcResult result =
        mockMvc
            .perform(
                post("/api/task_statuses")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "name": "%s",
                            "slug": "%s"
                        }
                        """
                            .formatted(name, slug)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value(name))
            .andExpect(jsonPath("$.slug").value(slug))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    // Get status by ID
    mockMvc
        .perform(
            get("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(name))
        .andExpect(jsonPath("$.slug").value(slug));

    // Get all statuses
    mockMvc
        .perform(get("/api/task_statuses").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(name)))
        .andExpect(content().string(containsString(slug)));

    // Partially update status
    String updatedName = "Updated-" + UUID.randomUUID();

    mockMvc
        .perform(
            put("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "%s"
                    }
                    """
                        .formatted(updatedName)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(updatedName))
        .andExpect(jsonPath("$.slug").value(slug));

    // Delete status
    mockMvc
        .perform(
            delete("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    // Verify deletion
    mockMvc
        .perform(
            get("/api/task_statuses/{id}", id.longValue())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void creatingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc
        .perform(
            post("/api/task_statuses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "New",
                        "slug": "new"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void updatingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc
        .perform(
            put("/api/task_statuses/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "Updated"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void deletingStatusWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(delete("/api/task_statuses/1")).andExpect(status().isUnauthorized());
  }

  @Test
  void invalidStatusDataReturnsBadRequest() throws Exception {
    String token = jwtService.generateToken("test@example.com");

    mockMvc
        .perform(
            post("/api/task_statuses")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "",
                        "slug": "valid-slug"
                    }
                    """))
        .andExpect(status().isBadRequest());

    mockMvc
        .perform(
            post("/api/task_statuses")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "Valid name",
                        "slug": ""
                    }
                    """))
        .andExpect(status().isBadRequest());
  }
}
