package hexlet.code.app.services;

import hexlet.code.app.dto.TaskStatusRequest;
import hexlet.code.app.dto.TaskStatusResponse;
import hexlet.code.app.dto.TaskStatusUpdateRequest;
import java.util.List;

public interface TaskStatusService {

  TaskStatusResponse create(TaskStatusRequest request);

  TaskStatusResponse getById(Long id);

  List<TaskStatusResponse> getAll();

  TaskStatusResponse update(Long id, TaskStatusUpdateRequest request);

  void delete(Long id);
}
