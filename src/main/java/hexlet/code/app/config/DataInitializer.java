package hexlet.code.app.config;

import hexlet.code.app.models.Label;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.models.User;
import hexlet.code.app.repositories.LabelRepository;
import hexlet.code.app.repositories.TaskStatusRepository;
import hexlet.code.app.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

  private final UserRepository userRepository;
  private final TaskStatusRepository taskStatusRepository;
  private final LabelRepository labelRepository;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(
      UserRepository userRepository,
      TaskStatusRepository taskStatusRepository,
      LabelRepository labelRepository,
      PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.taskStatusRepository = taskStatusRepository;
    this.labelRepository = labelRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    String email = "hexlet@example.com";

    if (userRepository.findByEmail(email).isEmpty()) {
      User user = new User();
      user.setEmail(email);
      user.setPassword(passwordEncoder.encode("qwerty"));
      userRepository.save(user);
    }

    createStatusIfAbsent("Draft", "draft");
    createStatusIfAbsent("ToReview", "to_review");
    createStatusIfAbsent("ToBeFixed", "to_be_fixed");
    createStatusIfAbsent("ToPublish", "to_publish");
    createStatusIfAbsent("Published", "published");

    createLabelIfAbsent("feature");
    createLabelIfAbsent("bug");
  }

  private void createStatusIfAbsent(String name, String slug) {
    if (taskStatusRepository.findBySlug(slug).isEmpty()) {
      TaskStatus status = new TaskStatus();
      status.setName(name);
      status.setSlug(slug);
      taskStatusRepository.save(status);
    }
  }

  private void createLabelIfAbsent(String name) {
    if (labelRepository.findByName(name).isEmpty()) {
      Label label = new Label();
      label.setName(name);
      labelRepository.save(label);
    }
  }
}
