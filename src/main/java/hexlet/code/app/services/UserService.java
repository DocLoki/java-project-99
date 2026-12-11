package hexlet.code.app.services;

import hexlet.code.app.dto.UserRequest;
import hexlet.code.app.dto.UserResponse;
import hexlet.code.app.dto.UserUpdateRequest;
import hexlet.code.app.mappers.UserMapper;
import hexlet.code.app.models.User;
import hexlet.code.app.repositories.TaskRepository;
import hexlet.code.app.repositories.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final TaskRepository taskRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  public UserService(
      UserRepository userRepository,
      TaskRepository taskRepository,
      PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.taskRepository = taskRepository;
    this.passwordEncoder = passwordEncoder;
    this.userMapper = new UserMapper();
  }

  public UserResponse create(UserRequest request) {
    User user = new User();
    user.setFirstName(request.firstName());
    user.setLastName(request.lastName());
    user.setEmail(request.email());
    user.setPassword(passwordEncoder.encode(request.password()));

    return userMapper.toResponse(userRepository.save(user));
  }

  public UserResponse getById(Long id) {
    return userMapper.toResponse(findUser(id));
  }

  public List<UserResponse> getAll() {
    return userRepository.findAll().stream().map(userMapper::toResponse).toList();
  }

  public UserResponse update(Long id, UserUpdateRequest request) {
    User user = findUser(id);

    if (request.firstName() != null) {
      user.setFirstName(request.firstName());
    }
    if (request.lastName() != null) {
      user.setLastName(request.lastName());
    }
    if (request.email() != null) {
      user.setEmail(request.email());
    }
    if (request.password() != null) {
      user.setPassword(passwordEncoder.encode(request.password()));
    }

    return userMapper.toResponse(userRepository.save(user));
  }

  public void delete(Long id) {
    User user = findUser(id);

    if (taskRepository.existsByAssignee(user)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "User is assigned to tasks and cannot be deleted");
    }

    userRepository.delete(user);
  }

  public boolean isOwner(Long id, String email) {
    return userRepository.findById(id).map(user -> user.getEmail().equals(email)).orElse(false);
  }

  private User findUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }
}
