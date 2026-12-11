package com.thadsayan.heracles.exercise.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Equipment required for an exercise")
public enum Equipment {
    MACHINE,
    BARBELL,
    DUMBBELL,
    CABLE,
    BODY_WEIGHT,
    OTHER
}
