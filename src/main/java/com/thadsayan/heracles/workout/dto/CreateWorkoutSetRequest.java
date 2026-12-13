package com.thadsayan.heracles.workout.dto;

import com.thadsayan.heracles.workout.enums.SetType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateWorkoutSetRequest {
    @NotNull(message = "Set set must have a type")
    private SetType type;
    @Schema(description = "Sequential set number within the exercise", example = "2", minimum = "0")
    @Min(value = 0, message = "Set number must be at least 0")
    private int setNum;
    @Schema(description = "Weight in whole kilograms (kg); use integer kg, for example 32 means 32 kg", example = "32", minimum = "0")
    @NotNull(message = "Weight is required")
    @Min(value = 0, message = "Set weight must be at least 0 kg")
    private Integer weight;
    @Schema(description = "Number of repetitions for the set", example = "10")
    @NotNull(message = "Set must be associated with a number of repetitions")
    @Min(value = 0, message = "Set repetitions must be at least 0")
    private Integer repetitions;
}
