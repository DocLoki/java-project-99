package hexlet.code.app.dto;

import java.time.LocalDate;

public record LabelResponse(Long id, String name, LocalDate createdAt) {}
