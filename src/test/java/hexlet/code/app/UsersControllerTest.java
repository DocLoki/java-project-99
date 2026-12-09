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
class UsersControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void userCrudLifecycle() throws Exception {
    String email = "user-" + UUID.randomUUID() + "@example.com";
    String password = "some-password";

    // Create user
    MvcResult result =
        mockMvc
            .perform(
                post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "email": "%s",
                            "firstName": "Jack",
                            "lastName": "Jones",
                            "password": "%s"
                        }
                        """
                            .formatted(email, password)))
            .andExpect(status().is2xxSuccessful())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.firstName").value("Jack"))
            .andExpect(jsonPath("$.lastName").value("Jones"))
            .andExpect(jsonPath("$.createdAt").exists())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();

    Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

    // Get user by ID
    mockMvc
        .perform(get("/api/users/{id}", id.longValue()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(email))
        .andExpect(jsonPath("$.password").doesNotExist());

    // Get all users
    mockMvc
        .perform(get("/api/users"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(email)))
        .andExpect(content().string(not(containsString(password))));

    // Partially update user
    String updatedEmail = "updated-" + email;

    mockMvc
        .perform(
            put("/api/users/{id}", id.longValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "email": "%s"
                    }
                    """
                        .formatted(updatedEmail)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(updatedEmail))
        .andExpect(jsonPath("$.firstName").value("Jack"))
        .andExpect(jsonPath("$.lastName").value("Jones"))
        .andExpect(jsonPath("$.password").doesNotExist());

    // Delete user
    mockMvc
        .perform(delete("/api/users/{id}", id.longValue()))
        .andExpect(status().is2xxSuccessful());

    // Verify deletion
    mockMvc.perform(get("/api/users/{id}", id.longValue())).andExpect(status().isNotFound());
  }

  @Test
  void invalidUserDataReturnsBadRequest() throws Exception {
    // Invalid email
    mockMvc
        .perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "email": "invalid-email",
                        "password": "qwerty"
                    }
                    """))
        .andExpect(status().isBadRequest());

    // Password is too short
    mockMvc
        .perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "email": "valid@example.com",
                        "password": "ab"
                    }
                    """))
        .andExpect(status().isBadRequest());
  }
}
