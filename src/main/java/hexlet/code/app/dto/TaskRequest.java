package hexlet.code.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record TaskRequest(
    Integer index,
    @NotNull @Size(min = 1) String title,
    String content,
    @NotNull @Size(min = 1) String status,
    @JsonProperty("assignee_id") Long assigneeId,
    List<Long> labels) {}
