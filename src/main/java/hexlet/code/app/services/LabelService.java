package hexlet.code.app.services;

import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.LabelUpdateRequest;
import hexlet.code.app.models.Label;
import hexlet.code.app.repositories.LabelRepository;
import hexlet.code.app.repositories.TaskRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LabelService {

  private final LabelRepository labelRepository;
  private final TaskRepository taskRepository;

  public LabelService(LabelRepository labelRepository, TaskRepository taskRepository) {
    this.labelRepository = labelRepository;
    this.taskRepository = taskRepository;
  }

  @Transactional
  public LabelResponse create(LabelRequest request) {
    if (labelRepository.existsByName(request.name())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Label already exists");
    }

    Label label = new Label();
    label.setName(request.name());

    return toResponse(labelRepository.save(label));
  }

  @Transactional(readOnly = true)
  public LabelResponse getById(Long id) {
    return toResponse(findLabel(id));
  }

  @Transactional(readOnly = true)
  public List<LabelResponse> getAll() {
    return labelRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional
  public LabelResponse update(Long id, LabelUpdateRequest request) {
    Label label = findLabel(id);

    if (request.name() != null) {
      if (labelRepository
          .findByName(request.name())
          .filter(existing -> !existing.getId().equals(id))
          .isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Label already exists");
      }

      label.setName(request.name());
    }

    return toResponse(labelRepository.save(label));
  }

  @Transactional
  public void delete(Long id) {
    Label label = findLabel(id);

    if (taskRepository.existsByLabelsContaining(label)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Label is used by tasks and cannot be deleted");
    }

    labelRepository.delete(label);
  }

  private Label findLabel(Long id) {
    return labelRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Label not found"));
  }

  private LabelResponse toResponse(Label label) {
    return new LabelResponse(label.getId(), label.getName(), label.getCreatedAt());
  }
}
