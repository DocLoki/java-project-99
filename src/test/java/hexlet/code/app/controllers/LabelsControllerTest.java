package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelUpdateRequest;
import hexlet.code.app.services.JwtService;
import java.util.UUID;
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
class LabelsControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JwtService jwtService;

  @Autowired private ObjectMapper objectMapper;

  @Test
  void labelCrudLifecycle() throws Exception {
    String token = jwtService.generateToken("test@example.com");
    String labelName = "Test label " + UUID.randomUUID();
    String updatedLabelName = "Updated label " + UUID.randomUUID();

    LabelRequest createRequest = new LabelRequest(labelName);

    String requestBody = objectMapper.writeValueAsString(createRequest);

    MvcResult result =
        mockMvc
            .perform(
                post("/api/labels")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value(labelName))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(get("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(labelName));

    mockMvc
        .perform(get("/api/labels").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.name == '%s')]".formatted(labelName)).exists());

    LabelUpdateRequest updateRequest = new LabelUpdateRequest(updatedLabelName);

    String updateBody = objectMapper.writeValueAsString(updateRequest);

    mockMvc
        .perform(
            put("/api/labels/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(updatedLabelName));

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
    String labelName = "Duplicate label " + UUID.randomUUID();

    LabelRequest request = new LabelRequest(labelName);
    String requestBody = objectMapper.writeValueAsString(request);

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

    LabelRequest request = new LabelRequest("ab");
    String requestBody = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isBadRequest());
  }

  @Test
  void gettingLabelsWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/labels")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingLabelWithoutTokenReturnsUnauthorized() throws Exception {
    LabelRequest request = new LabelRequest("Test label " + UUID.randomUUID());
    String requestBody = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(post("/api/labels").contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isUnauthorized());
  }
}
