package hexlet.code.app.repositories;

import hexlet.code.app.models.Label;
import hexlet.code.app.models.Task;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

  boolean existsByAssignee(User assignee);

  boolean existsByTaskStatus(TaskStatus taskStatus);

  boolean existsByLabelsContaining(Label label);
}
