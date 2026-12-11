package com.thadsayan.heracles.workout.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Purpose or intensity of a workout set")
public enum SetType {
    WARM_UP,
    WORKING,
    FAILURE
}
