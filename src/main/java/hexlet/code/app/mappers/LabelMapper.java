package hexlet.code.app.mappers;

import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.models.Label;
import org.springframework.stereotype.Component;

@Component
public class LabelMapper {

  public LabelResponse toResponse(Label label) {
    return new LabelResponse(label.getId(), label.getName(), label.getCreatedAt());
  }
}
