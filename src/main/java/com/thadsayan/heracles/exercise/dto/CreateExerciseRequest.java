package com.thadsayan.heracles.exercise.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateExerciseRequest {

    @Schema(description = "Equipment required for the exercise", example = "DUMBBELL")
    @NotNull(message = "Exercise must have equipment")
    public Equipment equipment;
    @Schema(description = "Display name of the custom exercise", example = "Incline Dumbbell Press", maxLength = 255)
    @NotBlank(message = "Exercise must have a name")
    @Size(max = 255, message = "Exercise name must be less than 255 characters")
    private String name;
    @Schema(description = "Muscle groups primarily targeted by the exercise", example = "[\"CHEST\", \"TRICEPS\"]")
    @NotEmpty(message = "Exercise must have at least one primary muscle group")
    @Size(max = 5, message = "At most 5 primary muscle groups")
    private List<@NotNull MuscleGroup> primaryMuscleGroups;
    @Schema(description = "Muscle groups secondarily targeted by the exercise", example = "[\"SHOULDERS\"]")
    @Size(max = 5, message = "At most 5 secondary muscle groups")
    private List<@NotNull MuscleGroup> secondaryMuscleGroups;

    public List<MuscleGroup> getSecondaryMuscleGroups() {
        return secondaryMuscleGroups == null ? List.of() : secondaryMuscleGroups;
    }

    @JsonIgnore
    @AssertTrue(message = "Muscle groups must be unique and can't be both primary and secondary")
    public boolean isMuscleGroupsValid() {
        if (primaryMuscleGroups == null) return true;
        Set<MuscleGroup> primary = new HashSet<>(primaryMuscleGroups);
        Set<MuscleGroup> secondary = new HashSet<>(getSecondaryMuscleGroups());
        return primary.size() == primaryMuscleGroups.size()
                && secondary.size() == getSecondaryMuscleGroups().size()
                && Collections.disjoint(primary, secondary);
    }
}
