package hexlet.code.app.controllers;

import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusResponse;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import hexlet.code.app.services.TaskStatusService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/task_statuses")
public class TaskStatusesController {

  private final TaskStatusService taskStatusService;

  public TaskStatusesController(TaskStatusService taskStatusService) {
    this.taskStatusService = taskStatusService;
  }

  @GetMapping("/{id}")
  public TaskStatusResponse getById(@PathVariable Long id) {
    return taskStatusService.getById(id);
  }

  @GetMapping
  public ResponseEntity<List<TaskStatusResponse>> getAll() {
    List<TaskStatusResponse> statuses = taskStatusService.getAll();

    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(statuses.size()))
        .body(statuses);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskStatusResponse create(@Valid @RequestBody TaskStatusRequest request) {
    return taskStatusService.create(request);
  }

  @PutMapping("/{id}")
  public TaskStatusResponse update(
      @PathVariable Long id, @Valid @RequestBody TaskStatusUpdateRequest request) {
    return taskStatusService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    taskStatusService.delete(id);
  }
}
