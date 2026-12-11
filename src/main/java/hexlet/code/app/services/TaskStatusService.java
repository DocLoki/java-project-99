package hexlet.code.app.services;

import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusResponse;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.repositories.TaskRepository;
import hexlet.code.app.repositories.TaskStatusRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskStatusService {

  private final TaskStatusRepository taskStatusRepository;
  private final TaskRepository taskRepository;

  public TaskStatusService(
      TaskStatusRepository taskStatusRepository, TaskRepository taskRepository) {
    this.taskStatusRepository = taskStatusRepository;
    this.taskRepository = taskRepository;
  }

  public TaskStatusResponse create(TaskStatusRequest request) {
    checkUniqueName(request.name(), null);
    checkUniqueSlug(request.slug(), null);

    TaskStatus taskStatus = new TaskStatus();
    taskStatus.setName(request.name());
    taskStatus.setSlug(request.slug());

    return toResponse(taskStatusRepository.save(taskStatus));
  }

  public TaskStatusResponse getById(Long id) {
    return toResponse(findTaskStatus(id));
  }

  public List<TaskStatusResponse> getAll() {
    return taskStatusRepository.findAll().stream().map(this::toResponse).toList();
  }

  public TaskStatusResponse update(Long id, TaskStatusUpdateRequest request) {
    TaskStatus taskStatus = findTaskStatus(id);

    if (request.name() != null) {
      checkUniqueName(request.name(), id);
      taskStatus.setName(request.name());
    }

    if (request.slug() != null) {
      checkUniqueSlug(request.slug(), id);
      taskStatus.setSlug(request.slug());
    }

    return toResponse(taskStatusRepository.save(taskStatus));
  }

  public void delete(Long id) {
    TaskStatus taskStatus = findTaskStatus(id);

    if (taskRepository.existsByTaskStatus(taskStatus)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Task status is used by tasks and cannot be deleted");
    }

    taskStatusRepository.delete(taskStatus);
  }

  private void checkUniqueName(String name, Long id) {
    taskStatusRepository.findAll().stream()
        .filter(status -> status.getName().equals(name))
        .filter(status -> !status.getId().equals(id))
        .findAny()
        .ifPresent(status -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, "Task status name already exists");
        });
  }

  private void checkUniqueSlug(String slug, Long id) {
    taskStatusRepository
        .findBySlug(slug)
        .filter(status -> !status.getId().equals(id))
        .ifPresent(status -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, "Task status slug already exists");
        });
  }

  private TaskStatus findTaskStatus(Long id) {
    return taskStatusRepository
        .findById(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task status not found"));
  }

  private TaskStatusResponse toResponse(TaskStatus taskStatus) {
    return new TaskStatusResponse(
        taskStatus.getId(), taskStatus.getName(), taskStatus.getSlug(), taskStatus.getCreatedAt());
  }
}
