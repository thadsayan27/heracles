package com.thadsayan.heracles.workout.dto;

import com.thadsayan.heracles.workout.enums.SetType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkoutSetDTO {
    private UUID id;
    private SetType type;
    @Schema(description = "Sequential set number within the exercise", example = "2", minimum = "0")
    private int setNum;
    @Schema(description = "Weight in whole kilograms (kg)", example = "32", minimum = "0")
    private int weight;
    private int repetitions;
}
