package com.thadsayan.heracles.exercise.dto;

import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record FilterRequest(
        @Schema(description = "Search filter", example = "Bench Press")
        String search,
        @Schema(description = "Muscle groups to filter by", example = "CHEST,BACK")
        Set<MuscleGroup> muscleGroups,
        @Schema(description ="Equipment to filter by", example = "MACHINE,BARBELL")
        Set<Equipment> equipment
) {}
