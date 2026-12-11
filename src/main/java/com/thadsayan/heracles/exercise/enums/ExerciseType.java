package com.thadsayan.heracles.exercise.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Whether an exercise is preset or user-created")
public enum ExerciseType {
    PRESET,
    CUSTOM
}
