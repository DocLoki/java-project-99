package hexlet.code.app.controllers;

import hexlet.code.app.dto.LoginRequest;
import hexlet.code.app.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping(value = "/login", produces = MediaType.TEXT_PLAIN_VALUE)
  public String login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }
}
