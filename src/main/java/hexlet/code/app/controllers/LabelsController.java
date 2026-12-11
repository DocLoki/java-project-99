package hexlet.code.app.controllers;

import hexlet.code.app.dto.LabelRequest;
import hexlet.code.app.dto.LabelResponse;
import hexlet.code.app.dto.LabelUpdateRequest;
import hexlet.code.app.services.LabelService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/labels")
public class LabelsController {

  private final LabelService labelService;

  public LabelsController(LabelService labelService) {
    this.labelService = labelService;
  }

  @GetMapping("/{id}")
  public LabelResponse getById(@PathVariable Long id) {
    return labelService.getById(id);
  }

  @GetMapping
  public ResponseEntity<List<LabelResponse>> getAll() {
    List<LabelResponse> labels = labelService.getAll();

    return ResponseEntity.ok().header("X-Total-Count", String.valueOf(labels.size())).body(labels);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LabelResponse create(@Valid @RequestBody LabelRequest request) {
    return labelService.create(request);
  }

  @PutMapping("/{id}")
  public LabelResponse update(
      @PathVariable Long id, @Valid @RequestBody LabelUpdateRequest request) {
    return labelService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    labelService.delete(id);
  }
}
