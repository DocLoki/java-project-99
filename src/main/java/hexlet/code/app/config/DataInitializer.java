package hexlet.code.app.config;

import hexlet.code.app.models.User;
import hexlet.code.app.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    String email = "hexlet@example.com";

    if (userRepository.findByEmail(email).isEmpty()) {
      User admin = new User();
      admin.setEmail(email);
      admin.setPassword(passwordEncoder.encode("qwerty"));

      userRepository.save(admin);
    }
  }
}
