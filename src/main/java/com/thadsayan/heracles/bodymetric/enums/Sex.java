package com.thadsayan.heracles.bodymetric.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = "Sex used for body metrics")
public enum Sex {
    MALE,
    FEMALE,
    OTHER
}
