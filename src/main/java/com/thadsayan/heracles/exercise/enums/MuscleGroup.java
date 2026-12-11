package com.thadsayan.heracles.exercise.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Muscle group targeted by an exercise")
public enum MuscleGroup {
    ABDOMINAL,
    ABDUCTORS,
    ADDUCTORS,
    BICEPS,
    CALVES,
    CHEST,
    FOREARMS,
    GLUTES,
    HAMSTRINGS,
    LATS,
    LOWER_BACK,
    NECK,
    QUADRICEPS,
    SHOULDERS,
    TRAPS,
    TRICEPS,
    UPPER_BACK,
    OTHER
}
