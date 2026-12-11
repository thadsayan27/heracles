package com.thadsayan.heracles.workout.dto;

import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkoutExerciseDTO {
    private UUID id;
    private ExerciseDTO exercise;
    private List<WorkoutSetDTO> sets;
    @Schema(description = "Sequential exercise number within the workout", example = "1", minimum = "0")
    private int exerciseNum;
}
