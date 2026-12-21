package hexlet.code.app.services;

import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.LabelUpdateRequest;
import hexlet.code.app.exceptions.ResourceNotFoundException;
import hexlet.code.app.mappers.LabelMapper;
import hexlet.code.app.models.Label;
import hexlet.code.app.repositories.LabelRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LabelServiceImpl implements LabelService {

  private final LabelRepository labelRepository;
  private final LabelMapper labelMapper;

  public LabelServiceImpl(LabelRepository labelRepository, LabelMapper labelMapper) {
    this.labelRepository = labelRepository;
    this.labelMapper = labelMapper;
  }

  @Override
  @Transactional
  public LabelResponse create(LabelRequest request) {
    Label label = new Label();
    label.setName(request.name());

    return labelMapper.toResponse(labelRepository.save(label));
  }

  @Override
  @Transactional(readOnly = true)
  public LabelResponse getById(Long id) {
    return labelMapper.toResponse(findLabel(id));
  }

  @Override
  @Transactional(readOnly = true)
  public List<LabelResponse> getAll() {
    return labelRepository.findAll().stream().map(labelMapper::toResponse).toList();
  }

  @Override
  @Transactional
  public LabelResponse update(Long id, LabelUpdateRequest request) {
    Label label = findLabel(id);

    if (request.name() != null) {
      label.setName(request.name());
    }

    return labelMapper.toResponse(labelRepository.save(label));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    Label label = findLabel(id);
    labelRepository.delete(label);
  }

  private Label findLabel(Long id) {
    return labelRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
  }
}
