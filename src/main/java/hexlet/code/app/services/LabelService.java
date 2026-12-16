package hexlet.code.app.services;

import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.LabelUpdateRequest;
import java.util.List;

public interface LabelService {

  LabelResponse create(LabelRequest request);

  LabelResponse getById(Long id);

  List<LabelResponse> getAll();

  LabelResponse update(Long id, LabelUpdateRequest request);

  void delete(Long id);
}
