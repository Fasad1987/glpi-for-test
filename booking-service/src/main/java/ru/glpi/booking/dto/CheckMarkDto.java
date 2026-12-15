package ru.glpi.booking.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckMarkDto(@NotBlank String task, @NotBlank String engineer, boolean done) {
}
