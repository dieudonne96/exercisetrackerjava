package com.xceltechsolutions.etracker.exercise;

import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;
import java.util.UUID;

public record Exercise(
        @Id
        UUID id,
        @NotEmpty
        String nameOfExercise,
        String description,
        @NotEmpty
        String duration,
        @PositiveOrZero
        Integer numberOfSets,
        @PositiveOrZero
        Integer numberOfReps,
        LocalDateTime timeCreated,
        LocalDateTime timeUpdated
) {
}