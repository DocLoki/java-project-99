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
public class TaskStatusServiceImpl implements TaskStatusService {

  private final TaskStatusRepository taskStatusRepository;
  private final TaskStatusMapper taskStatusMapper;

  public TaskStatusServiceImpl(
      TaskStatusRepository taskStatusRepository, TaskStatusMapper taskStatusMapper) {
    this.taskStatusRepository = taskStatusRepository;
    this.taskStatusMapper = taskStatusMapper;
  }

  @Override
  public TaskStatusResponse create(TaskStatusRequest request) {
    TaskStatus taskStatus = new TaskStatus();
    taskStatus.setName(request.name());
    taskStatus.setSlug(request.slug());

    return taskStatusMapper.toResponse(taskStatusRepository.save(taskStatus));
  }

  @Override
  public TaskStatusResponse getById(Long id) {
    return taskStatusMapper.toResponse(findTaskStatus(id));
  }

  @Override
  public List<TaskStatusResponse> getAll() {
    return taskStatusRepository.findAll().stream().map(taskStatusMapper::toResponse).toList();
  }

  @Override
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

  @Override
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
