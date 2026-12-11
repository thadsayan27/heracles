package com.thadsayan.heracles.workout.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutDTO {
    private UUID id;
    private String name;
    @Schema(description = "Sequential workout number", example = "1", minimum = "0")
    private int workoutNum;
    private List<WorkoutExerciseDTO> exercises;
    @Schema(description = "When the workout was performed, in ISO-8601 UTC", example = "2026-07-05T17:30:00Z", format = "date-time")
    private Instant performedAt;
    @Schema(description = "Workout duration in whole minutes", example = "75", minimum = "0")
    private int durationMinutes;
}
