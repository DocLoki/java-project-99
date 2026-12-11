package hexlet.code.app.repositories;

import hexlet.code.app.models.Label;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabelRepository extends JpaRepository<Label, Long> {

  Optional<Label> findByName(String name);

  boolean existsByName(String name);
}
