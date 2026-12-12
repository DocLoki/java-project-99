package hexlet.code.app.controllers;

import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskResponse;
import hexlet.code.app.dto.TaskUpdateRequest;
import hexlet.code.app.services.TaskService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TasksController {

  private final TaskService taskService;

  public TasksController(TaskService taskService) {
    this.taskService = taskService;
  }

  @GetMapping("/{id}")
  public TaskResponse getById(@PathVariable Long id) {
    return taskService.getById(id);
  }

  @GetMapping
  public ResponseEntity<List<TaskResponse>> getAll(
      @RequestParam(required = false) String titleCont,
      @RequestParam(required = false) Long assigneeId,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Long labelId) {
    List<TaskResponse> tasks = taskService.getAll(titleCont, assigneeId, status, labelId);

    return ResponseEntity.ok().header("X-Total-Count", String.valueOf(tasks.size())).body(tasks);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskResponse create(@Valid @RequestBody TaskRequest request) {
    return taskService.create(request);
  }

  @PutMapping("/{id}")
  public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
    return taskService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    taskService.delete(id);
  }
}
