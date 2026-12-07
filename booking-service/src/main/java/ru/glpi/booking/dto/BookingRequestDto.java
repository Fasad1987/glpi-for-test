package ru.glpi.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record BookingRequestDto(@NotBlank String engineer, @NotNull OffsetDateTime start, @NotNull OffsetDateTime end) {
}
