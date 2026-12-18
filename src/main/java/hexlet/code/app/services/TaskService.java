package hexlet.code.app.services;

import hexlet.code.app.dto.TaskRequest;
import hexlet.code.app.dto.TaskResponse;
import hexlet.code.app.dto.TaskUpdateRequest;
import java.util.List;

public interface TaskService {

  TaskResponse create(TaskRequest request);

  TaskResponse getById(Long id);

  List<TaskResponse> getAll(String titleCont, Long assigneeId, String status, Long labelId);

  TaskResponse update(Long id, TaskUpdateRequest request);

  void delete(Long id);
}
