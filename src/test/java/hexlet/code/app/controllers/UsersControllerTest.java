package hexlet.code.app;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.dto.UserRequest;
import hexlet.code.app.dto.UserUpdateRequest;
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
class UsersControllerTest {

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
  void userCrudLifecycle() throws Exception {
    String email = ModelGenerator.email();
    String password = "some-password";
    String userToken = jwtService.generateToken(email);

    UserRequest request = ModelGenerator.userRequest("Jack", "Jones", email, password);

    MvcResult result =
        mockMvc
            .perform(
                post("/api/users")
                    .header("Authorization", "Bearer " + userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().is2xxSuccessful())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.firstName").value("Jack"))
            .andExpect(jsonPath("$.lastName").value("Jones"))
            .andExpect(jsonPath("$.createdAt").exists())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    mockMvc
        .perform(
            get("/api/users/{id}", id.longValue()).header("Authorization", "Bearer " + userToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(email))
        .andExpect(jsonPath("$.password").doesNotExist());

    mockMvc
        .perform(get("/api/users").header("Authorization", "Bearer " + userToken))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(email)))
        .andExpect(content().string(not(containsString(password))));

    String updatedEmail = "updated-" + email;
    UserUpdateRequest updateRequest = ModelGenerator.userUpdateRequest(updatedEmail);

    mockMvc
        .perform(
            put("/api/users/{id}", id.longValue())
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(updatedEmail))
        .andExpect(jsonPath("$.firstName").value("Jack"))
        .andExpect(jsonPath("$.lastName").value("Jones"))
        .andExpect(jsonPath("$.password").doesNotExist());

    String updatedToken = jwtService.generateToken(updatedEmail);

    mockMvc
        .perform(
            delete("/api/users/{id}", id.longValue())
                .header("Authorization", "Bearer " + updatedToken))
        .andExpect(status().is2xxSuccessful());

    mockMvc
        .perform(
            get("/api/users/{id}", id.longValue())
                .header("Authorization", "Bearer " + updatedToken))
        .andExpect(status().isNotFound());
  }

  @Test
  void invalidUserDataReturnsBadRequest() throws Exception {
    UserRequest invalidEmailRequest =
        ModelGenerator.userRequest("Test", "User", "invalid-email", "qwerty");

    mockMvc
        .perform(
            post("/api/users")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidEmailRequest)))
        .andExpect(status().isBadRequest());

    UserRequest shortPasswordRequest =
        ModelGenerator.userRequest("Test", "User", ModelGenerator.email(), "ab");

    mockMvc
        .perform(
            post("/api/users")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shortPasswordRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void requestWithoutTokenReturnsUnauthorized() throws Exception {
    mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
  }

  @Test
  void userCannotUpdateOrDeleteAnotherUser() throws Exception {
    String ownerEmail = ModelGenerator.email();
    String ownerToken = jwtService.generateToken(ownerEmail);

    UserRequest ownerRequest = ModelGenerator.userRequest(ownerEmail);
    Number id = factory.createUser(ownerRequest, ownerToken);

    String anotherUserToken = jwtService.generateToken(ModelGenerator.email());

    UserUpdateRequest updateRequest = ModelGenerator.userUpdateRequest("Hacker", null, null, null);

    mockMvc
        .perform(
            put("/api/users/{id}", id.longValue())
                .header("Authorization", "Bearer " + anotherUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            delete("/api/users/{id}", id.longValue())
                .header("Authorization", "Bearer " + anotherUserToken))
        .andExpect(status().isForbidden());
  }
}
