package hexlet.code.app.controllers;

import hexlet.code.app.dto.UserRequest;
import hexlet.code.app.dto.UserResponse;
import hexlet.code.app.dto.UserUpdateRequest;
import hexlet.code.app.services.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UsersController {

  private final UserService userService;

  public UsersController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/{id}")
  public UserResponse getById(@PathVariable Long id) {
    return userService.getById(id);
  }

  @GetMapping
  public ResponseEntity<List<UserResponse>> getAll() {
    List<UserResponse> users = userService.getAll();

    return ResponseEntity.ok().header("X-Total-Count", String.valueOf(users.size())).body(users);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse create(@Valid @RequestBody UserRequest request) {
    return userService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("@userService.isOwner(#id, authentication.name)")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
    return userService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("@userService.isOwner(#id, authentication.name)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    userService.delete(id);
  }
}
