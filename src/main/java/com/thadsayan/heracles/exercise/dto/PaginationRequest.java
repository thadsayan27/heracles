package com.thadsayan.heracles.exercise.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationRequest {

    @Min(0)
    @Max(100_000)
    private int offset = 0;

    @Min(1)
    @Max(100)
    private int limit = 20;
}