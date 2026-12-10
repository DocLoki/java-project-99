package hexlet.code.app.dto;

import java.time.LocalDate;

public record TaskStatusResponse(Long id, String name, String slug, LocalDate createdAt) {}
