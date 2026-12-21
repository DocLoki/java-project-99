package hexlet.code.app;

import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelUpdateRequest;
import hexlet.code.app.dto.LoginRequest;
import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import hexlet.code.app.dto.TaskUpdateRequest;
import hexlet.code.app.dto.UserRequest;
import hexlet.code.app.dto.UserUpdateRequest;
import hexlet.code.app.models.User;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class ModelGenerator {

  private ModelGenerator() {}

  public static String uniqueValue() {
    return UUID.randomUUID().toString().replace("-", "");
  }

  public static String email() {
    return "user-" + uniqueValue() + "@example.com";
  }

  public static User user(String email, String encodedPassword) {
    User user = new User();
    user.setEmail(email);
    user.setPassword(encodedPassword);
    return user;
  }

  public static UserRequest userRequest() {
    return userRequest("Test", "User", email(), "password123");
  }

  public static UserRequest userRequest(String email) {
    return userRequest("Test", "User", email, "password123");
  }

  public static UserRequest userRequest(
      String firstName, String lastName, String email, String password) {
    return new UserRequest(firstName, lastName, email, password);
  }

  public static UserUpdateRequest userUpdateRequest() {
    return userUpdateRequest("Updated", "User", "updated-" + email(), "password123");
  }

  public static UserUpdateRequest userUpdateRequest(String email) {
    return userUpdateRequest(null, null, email, null);
  }

  public static UserUpdateRequest userUpdateRequest(
      String firstName, String lastName, String email, String password) {
    return new UserUpdateRequest(firstName, lastName, email, password);
  }

  public static LabelRequest labelRequest() {
    return labelRequest("label-" + uniqueValue());
  }

  public static LabelRequest labelRequest(String name) {
    return new LabelRequest(name);
  }

  public static LabelUpdateRequest labelUpdateRequest() {
    return new LabelUpdateRequest("updated-" + uniqueValue());
  }

  public static LoginRequest loginRequest(String email) {
    return loginRequest(email, "password123");
  }

  public static LoginRequest loginRequest(String email, String password) {
    return new LoginRequest(email, password);
  }

  public static TaskStatusRequest taskStatusRequest() {
    String value = uniqueValue();
    return taskStatusRequest("Status " + value, "status-" + value);
  }

  public static TaskStatusRequest taskStatusRequest(String name, String slug) {
    return new TaskStatusRequest(name, slug);
  }

  public static TaskStatusUpdateRequest taskStatusUpdateRequest() {
    String value = uniqueValue();
    return new TaskStatusUpdateRequest("Updated status " + value, "updated-status-" + value);
  }

  public static TaskStatusUpdateRequest taskStatusNameUpdateRequest() {
    return new TaskStatusUpdateRequest("Updated status " + uniqueValue(), null);
  }

  public static TaskRequest taskRequest() {
    return taskRequest("draft");
  }

  public static TaskRequest taskRequest(String status) {
    String value = uniqueValue();
    Integer index = ThreadLocalRandom.current().nextInt(1, 1_000_000);

    return new TaskRequest(index, "Task " + value, "Task content " + value, status, null, null);
  }

  public static TaskRequest taskRequest(String status, Long assigneeId, List<Long> labels) {
    String value = uniqueValue();

    return new TaskRequest(
        null, "Task " + value, "Task content " + value, status, assigneeId, labels);
  }

  public static TaskRequest taskRequest(
      Integer index, String title, String content, String status) {
    return new TaskRequest(index, title, content, status, null, null);
  }

  public static TaskRequest taskRequest(
      String title, String status, Long assigneeId, List<Long> labels) {
    return new TaskRequest(null, title, null, status, assigneeId, labels);
  }

  public static TaskRequest taskRequestWithoutTitle() {
    return new TaskRequest(null, null, null, "draft", null, List.of());
  }

  public static TaskUpdateRequest taskUpdateRequest() {
    String value = uniqueValue();

    return new TaskUpdateRequest(
        "Updated task " + value, "Updated content " + value, null, null, null, null);
  }

  public static TaskUpdateRequest taskUpdateRequest(String title, String content) {
    return new TaskUpdateRequest(title, content, null, null, null, null);
  }
}
