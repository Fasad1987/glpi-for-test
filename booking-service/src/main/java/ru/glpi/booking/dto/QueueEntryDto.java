package ru.glpi.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record QueueEntryDto(@NotBlank String engineer, @Min(1) @Max(10080) int minutes) {
}
