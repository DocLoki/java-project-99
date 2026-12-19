package hexlet.code.app.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import hexlet.code.app.ModelGenerator;
import hexlet.code.app.dto.LoginRequest;
import hexlet.code.app.models.User;
import hexlet.code.app.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

  private static final String PASSWORD = "password123";

  @Autowired private MockMvc mockMvc;

  @Autowired private UserRepository userRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  @Autowired private ObjectMapper objectMapper;

  private String email;

  @BeforeEach
  void setUp() {
    email = ModelGenerator.email();

    User user = ModelGenerator.user(email, passwordEncoder.encode(PASSWORD));
    userRepository.save(user);
  }

  @Test
  void testLoginSuccess() throws Exception {
    LoginRequest request = ModelGenerator.loginRequest(email, PASSWORD);

    String token =
        mockMvc
            .perform(
                post("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    assertNotNull(token);
    assertEquals(3, token.split("\\.").length);
  }

  @Test
  void testLoginWithWrongPassword() throws Exception {
    LoginRequest request = ModelGenerator.loginRequest(email, "wrong");

    mockMvc
        .perform(
            post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testLoginWithUnknownUser() throws Exception {
    LoginRequest request = ModelGenerator.loginRequest(ModelGenerator.email());

    mockMvc
        .perform(
            post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testLoginWithEmptyData() throws Exception {
    LoginRequest request = ModelGenerator.loginRequest("", "");

    mockMvc
        .perform(
            post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }
}
