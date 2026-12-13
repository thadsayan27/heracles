package com.thadsayan.heracles.workout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateWorkoutRequest {
    @NotBlank(message = "Workout must have a name")
    @Size(min = 1, max = 255, message = "Workout name must be between 1 and 255 characters")
    private String name;
    @Schema(description = "Zero-based or sequential workout number within the user's history", example = "1", minimum = "0")
    @NotNull(message = "Workout must have a number")
    @Min(value = 0, message = "Workout number must be at least 0")
    private Integer workoutNum;
    @NotNull(message = "Workout must have exercises")
    @Size(min = 1, message = "Workout must have at least one exercise")
    @Valid
    private List<CreateWorkoutExerciseRequest> exercises;
    @Schema(description = "When the workout was performed, in ISO-8601 UTC", example = "2026-07-05T17:30:00Z", format = "date-time")
    @NotNull(message = "Workout date is required")
    private Instant performedAt;
    @Schema(description = "Workout duration in whole minutes", example = "75", minimum = "0")
    @NotNull(message = "Workout duration is required")
    @Min(value = 0, message = "Duration must be at least 0 minutes")
    private Integer durationMinutes;
}
