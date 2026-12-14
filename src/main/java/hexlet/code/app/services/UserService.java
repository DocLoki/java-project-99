package hexlet.code.app.services;

import hexlet.code.app.dto.UserRequest;
import hexlet.code.app.dto.UserResponse;
import hexlet.code.app.dto.UserUpdateRequest;
import java.util.List;

public interface UserService {

  UserResponse create(UserRequest request);

  UserResponse getById(Long id);

  List<UserResponse> getAll();

  UserResponse update(Long id, UserUpdateRequest request);

  void delete(Long id);

  boolean isOwner(Long id, String email);
}
