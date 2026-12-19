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
class LabelsControllerTest {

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
  void labelCrudLifecycle() throws Exception {
    LabelRequest createRequest = ModelGenerator.labelRequest();
    String labelName = createRequest.name();

    MvcResult result =
        mockMvc
            .perform(
                post("/api/labels")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createRequest)))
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

    LabelUpdateRequest updateRequest = ModelGenerator.labelUpdateRequest();

    mockMvc
        .perform(
            put("/api/labels/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(updateRequest.name()));

    mockMvc
        .perform(delete("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(get("/api/labels/{id}", id).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void creatingLabelWithDuplicateNameReturnsConflict() throws Exception {
    LabelRequest request = ModelGenerator.labelRequest();

    factory.createLabel(request, token);

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isConflict());
  }

  @Test
  void creatingLabelWithShortNameReturnsBadRequest() throws Exception {
    LabelRequest request = ModelGenerator.labelRequest("ab");

    mockMvc
        .perform(
            post("/api/labels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void gettingLabelsWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/labels")).andExpect(status().isUnauthorized());
  }

  @Test
  void creatingLabelWithoutTokenReturnsUnauthorized() throws Exception {
    LabelRequest request = ModelGenerator.labelRequest();

    mockMvc
        .perform(
            post("/api/labels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }
}
