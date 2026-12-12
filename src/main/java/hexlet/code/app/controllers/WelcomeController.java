package hexlet.code.app.controllers;

import io.sentry.Sentry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

  @GetMapping("/welcome")
  public String welcome() {
    return "Welcome to Spring";
  }

  @GetMapping("/sentry-test")
  public String sentryTest() {
    try {
      throw new RuntimeException("Sentry integration test");
    } catch (RuntimeException exception) {
      Sentry.captureException(exception);
      Sentry.flush(2000);
      return "Sentry test event sent";
    }
  }
}
