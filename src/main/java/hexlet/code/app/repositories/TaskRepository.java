package hexlet.code.app.repositories;

import hexlet.code.app.models.Label;
import hexlet.code.app.models.Task;
import hexlet.code.app.models.TaskStatus;
import hexlet.code.app.models.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

  boolean existsByAssignee(User assignee);

  boolean existsByTaskStatus(TaskStatus taskStatus);

  boolean existsByLabelsContaining(Label label);

  @Query(
      """
      SELECT DISTINCT t FROM Task t
      LEFT JOIN FETCH t.assignee
      LEFT JOIN FETCH t.taskStatus
      LEFT JOIN FETCH t.labels
      LEFT JOIN t.labels l
      WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :titleCont, '%'))
        AND (:assigneeId IS NULL OR t.assignee.id = :assigneeId)
        AND (:status IS NULL OR t.taskStatus.slug = :status)
        AND (:labelId IS NULL OR l.id = :labelId)
      """)
  List<Task> findByFilters(
      @Param("titleCont") String titleCont,
      @Param("assigneeId") Long assigneeId,
      @Param("status") String status,
      @Param("labelId") Long labelId);

  @Query(
      """
      SELECT DISTINCT t FROM Task t
      LEFT JOIN FETCH t.assignee
      LEFT JOIN FETCH t.taskStatus
      LEFT JOIN FETCH t.labels
      LEFT JOIN t.labels l
      WHERE (:assigneeId IS NULL OR t.assignee.id = :assigneeId)
        AND (:status IS NULL OR t.taskStatus.slug = :status)
        AND (:labelId IS NULL OR l.id = :labelId)
      """)
  List<Task> findByFiltersWithoutTitle(
      @Param("assigneeId") Long assigneeId,
      @Param("status") String status,
      @Param("labelId") Long labelId);
}
