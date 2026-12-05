package com.thadsayan.heracles.exercise.dto;

import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseDTO {
    private UUID id;
    private String name;
    private List<MuscleGroup> primaryMuscleGroups;
    private List<MuscleGroup> secondaryMuscleGroups;
    private ExerciseType exerciseType;
    private Equipment equipment;
}
