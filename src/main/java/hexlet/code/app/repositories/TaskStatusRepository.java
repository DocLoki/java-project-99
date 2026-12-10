package hexlet.code.app.repositories;

import hexlet.code.app.models.TaskStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskStatusRepository extends JpaRepository<TaskStatus, Long> {

  Optional<TaskStatus> findBySlug(String slug);

  boolean existsByName(String name);

  boolean existsBySlug(String slug);
}
