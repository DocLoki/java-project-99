package hexlet.code.app.mappers;

import hexlet.code.app.dto.TaskStatusResponse;
import hexlet.code.app.models.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskStatusMapper {

  public TaskStatusResponse toResponse(TaskStatus taskStatus) {
    return new TaskStatusResponse(
        taskStatus.getId(), taskStatus.getName(), taskStatus.getSlug(), taskStatus.getCreatedAt());
  }
}
