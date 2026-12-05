package com.thadsayan.heracles.exercise.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateExerciseRequest {

    @NotBlank(message = "Exercise must have a name")
    @Size(max = 255, message = "Exercise name must be less than 255 characters")
    private String name;

    @NotEmpty(message = "Exercise must have at least one primary muscle group")
    @Size(max = 5, message = "At most 5 primary muscle groups")
    private List<@NotNull MuscleGroup> primaryMuscleGroups;

    @Size(max = 5, message = "At most 5 secondary muscle groups")
    private List<@NotNull MuscleGroup> secondaryMuscleGroups;

    public List<MuscleGroup> getSecondaryMuscleGroups() {
        return secondaryMuscleGroups == null ? List.of() : secondaryMuscleGroups;
    }

    @NotNull(message = "Exercise must have an exercise type")
    public Equipment equipment;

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
