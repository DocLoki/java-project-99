package hexlet.code.app.mappers;

import hexlet.code.app.dto.UserResponse;
import hexlet.code.app.models.User;

public class UserMapper {

  public UserResponse toResponse(User user) {
    return new UserResponse(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmail(),
        user.getCreatedAt(),
        user.getUpdatedAt());
  }
}
