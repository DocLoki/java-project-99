package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.services.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class LabelsControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Test
  void labelCrudLifecycle() throws Exception {
    String token = jwtService.generateToken("test@example.com");

    String requestBody =
        """
        {
            "name": "Test label"
        }
        """;

    MvcResult result =
        mockMvc
            .perform(
                post("/api/labels")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("Test label"))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(get("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Test label"));

    mockMvc
        .perform(get("/api/labels").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.name == 'Test label')]").exists());

    String updateBody =
        """
        {
            "name": "Updated label"
        }
        """;

    mockMvc
        .perform(
            put("/api/labels/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated label"));

    mockMvc
        .perform(delete("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(get("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void creatingLabelWithDuplicateNameReturnsConflict() throws Exception {
    String token = jwtService.generateToken("test@example.com");
    String requestBody =
        """
        {
            "name": "Duplicate label"
        }
        """;

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isCreated());

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isConflict());
  }

  @Test
  void creatingLabelWithShortNameReturnsBadRequest() throws Exception {
    String token = jwtService.generateToken("test@example.com");

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "ab"
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void gettingLabelsWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/labels")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingLabelWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc
        .perform(
            post("/api/labels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "Test label"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }
}
