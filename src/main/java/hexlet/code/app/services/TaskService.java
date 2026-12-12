package hexlet.code.app.services;

import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskResponse;
import hexlet.code.app.dto.TaskUpdateRequest;
import hexlet.code.app.models.Label;
import hexlet.code.app.models.Task;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.models.User;
import hexlet.code.app.repositories.LabelRepository;
import hexlet.code.app.repositories.TaskRepository;
import hexlet.code.app.repositories.TaskStatusRepository;
import hexlet.code.app.repositories.UserRepository;
import java.util.HashSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {

  private final TaskRepository taskRepository;
  private final TaskStatusRepository taskStatusRepository;
  private final UserRepository userRepository;
  private final LabelRepository labelRepository;

  public TaskService(
      TaskRepository taskRepository,
      TaskStatusRepository taskStatusRepository,
      UserRepository userRepository,
      LabelRepository labelRepository) {
    this.taskRepository = taskRepository;
    this.taskStatusRepository = taskStatusRepository;
    this.userRepository = userRepository;
    this.labelRepository = labelRepository;
  }

  @Transactional
  public TaskResponse create(TaskRequest request) {
    Task task = new Task();

    task.setName(request.title());
    task.setIndex(request.index());
    task.setDescription(request.content());
    task.setTaskStatus(findStatusBySlug(request.status()));

    if (request.assigneeId() != null) {
      task.setAssignee(findUser(request.assigneeId()));
    }

    if (request.labels() != null) {
      task.setLabels(new HashSet<>(findLabels(request.labels())));
    }

    return toResponse(taskRepository.save(task));
  }

  @Transactional(readOnly = true)
  public TaskResponse getById(Long id) {
    return toResponse(findTask(id));
  }

  @Transactional(readOnly = true)
  public List<TaskResponse> getAll(String titleCont, Long assigneeId, String status, Long labelId) {
    return taskRepository.findByFilters(titleCont, assigneeId, status, labelId).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional
  public TaskResponse update(Long id, TaskUpdateRequest request) {
    Task task = findTask(id);

    if (request.title() != null) {
      task.setName(request.title());
    }

    if (request.content() != null) {
      task.setDescription(request.content());
    }

    if (request.status() != null) {
      task.setTaskStatus(findStatusBySlug(request.status()));
    }

    if (request.index() != null) {
      task.setIndex(request.index());
    }

    if (request.assigneeId() != null) {
      task.setAssignee(findUser(request.assigneeId()));
    }

    if (request.labels() != null) {
      task.setLabels(new HashSet<>(findLabels(request.labels())));
    }

    return toResponse(taskRepository.save(task));
  }

  @Transactional
  public void delete(Long id) {
    taskRepository.delete(findTask(id));
  }

  private Task findTask(Long id) {
    return taskRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
  }

  private TaskStatus findStatusBySlug(String slug) {
    return taskStatusRepository
        .findBySlug(slug)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task status not found"));
  }

  private User findUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }

  private List<Label> findLabels(List<Long> ids) {
    return ids.stream()
        .map(id ->
            labelRepository
                .findById(id)
                .orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Label not found")))
        .toList();
  }

  private TaskResponse toResponse(Task task) {
    Long assigneeId = task.getAssignee() == null ? null : task.getAssignee().getId();

    List<LabelResponse> labels =
        task.getLabels().stream()
            .map(label -> new LabelResponse(label.getId(), label.getName(), label.getCreatedAt()))
            .toList();

    return new TaskResponse(
        task.getId(),
        task.getIndex(),
        task.getCreatedAt(),
        assigneeId,
        task.getName(),
        task.getDescription(),
        task.getTaskStatus().getSlug(),
        labels);
  }
}
