package hexlet.code.app.services;

import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskResponse;
import hexlet.code.app.dto.TaskUpdateRequest;
import hexlet.code.app.exceptions.ResourceNotFoundException;
import hexlet.code.app.mappers.TaskMapper;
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
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskServiceImpl implements TaskService {

  private final TaskRepository taskRepository;
  private final TaskStatusRepository taskStatusRepository;
  private final UserRepository userRepository;
  private final LabelRepository labelRepository;
  private final TaskMapper taskMapper;

  public TaskServiceImpl(
      TaskRepository taskRepository,
      TaskStatusRepository taskStatusRepository,
      UserRepository userRepository,
      LabelRepository labelRepository) {
    this.taskRepository = taskRepository;
    this.taskStatusRepository = taskStatusRepository;
    this.userRepository = userRepository;
    this.labelRepository = labelRepository;
    this.taskMapper = new TaskMapper();
  }

  @Override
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

    return taskMapper.toResponse(taskRepository.save(task));
  }

  @Override
  @Transactional(readOnly = true)
  public TaskResponse getById(Long id) {
    return taskMapper.toResponse(findTask(id));
  }

  @Override
  @Transactional(readOnly = true)
  public List<TaskResponse> getAll(String titleCont, Long assigneeId, String status, Long labelId) {
    return taskRepository.findByFilters(titleCont, assigneeId, status, labelId).stream()
        .map(taskMapper::toResponse)
        .toList();
  }

  @Override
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

    return taskMapper.toResponse(taskRepository.save(task));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    taskRepository.delete(findTask(id));
  }

  private Task findTask(Long id) {
    return taskRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
  }

  private TaskStatus findStatusBySlug(String slug) {
    return taskStatusRepository
        .findBySlug(slug)
        .orElseThrow(() -> new ResourceNotFoundException("Task status not found"));
  }

  private User findUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
  }

  private List<Label> findLabels(List<Long> ids) {
    List<Label> labels = labelRepository.findAllById(ids);

    Map<Long, Label> labelsById =
        labels.stream().collect(Collectors.toMap(Label::getId, Function.identity()));

    return ids.stream()
        .map(id -> {
          Label label = labelsById.get(id);

          if (label == null) {
            throw new ResourceNotFoundException("Label not found");
          }

          return label;
        })
        .distinct()
        .toList();
  }
}
