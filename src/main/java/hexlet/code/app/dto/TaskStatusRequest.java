package hexlet.code.app.dto;

import jakarta.validation.constraints.NotBlank;

public record TaskStatusRequest(@NotBlank String name, @NotBlank String slug) {}
