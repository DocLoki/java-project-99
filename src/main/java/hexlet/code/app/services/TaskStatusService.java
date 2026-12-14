package hexlet.code.app.services;

import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusResponse;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import hexlet.code.app.exceptions.ResourceNotFoundException;
import hexlet.code.app.mappers.TaskStatusMapper;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.repositories.TaskStatusRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskStatusService {

  private final TaskStatusRepository taskStatusRepository;
  private final TaskStatusMapper taskStatusMapper;

  public TaskStatusService(TaskStatusRepository taskStatusRepository) {
    this.taskStatusRepository = taskStatusRepository;
    this.taskStatusMapper = new TaskStatusMapper();
  }

  public TaskStatusResponse create(TaskStatusRequest request) {
    TaskStatus taskStatus = new TaskStatus();
    taskStatus.setName(request.name());
    taskStatus.setSlug(request.slug());

    return taskStatusMapper.toResponse(taskStatusRepository.save(taskStatus));
  }

  public TaskStatusResponse getById(Long id) {
    return taskStatusMapper.toResponse(findTaskStatus(id));
  }

  public List<TaskStatusResponse> getAll() {
    return taskStatusRepository.findAll().stream().map(taskStatusMapper::toResponse).toList();
  }

  public TaskStatusResponse update(Long id, TaskStatusUpdateRequest request) {
    TaskStatus taskStatus = findTaskStatus(id);

    if (request.name() != null) {
      taskStatus.setName(request.name());
    }

    if (request.slug() != null) {
      taskStatus.setSlug(request.slug());
    }

    return taskStatusMapper.toResponse(taskStatusRepository.save(taskStatus));
  }

  public void delete(Long id) {
    TaskStatus taskStatus = findTaskStatus(id);
    taskStatusRepository.delete(taskStatus);
  }

  private TaskStatus findTaskStatus(Long id) {
    return taskStatusRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Task status not found"));
  }
}
