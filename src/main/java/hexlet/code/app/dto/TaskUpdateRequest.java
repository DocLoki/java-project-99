package hexlet.code.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record TaskUpdateRequest(
    @Size(min = 1) String title,
    String content,
    @Size(min = 1) String status,
    Integer index,
    @JsonProperty("assignee_id") Long assigneeId,
    List<Long> labels) {}
