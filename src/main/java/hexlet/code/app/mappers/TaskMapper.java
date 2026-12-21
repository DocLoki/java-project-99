package hexlet.code.app.mappers;

import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.TaskResponse;
import hexlet.code.app.models.Task;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

  public TaskResponse toResponse(Task task) {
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
