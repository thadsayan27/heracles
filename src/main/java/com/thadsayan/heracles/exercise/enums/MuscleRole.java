package com.thadsayan.heracles.exercise.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Role of a muscle in an exercise")
public enum MuscleRole {
    PRIMARY,
    SECONDARY
}