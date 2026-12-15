package com.thadsayan.heracles.common.pagination;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Getter;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
public class OffsetPaginationRequest {

    @Schema(description = "Number of records to skip", example = "0", defaultValue = "0", minimum = "0", maximum = "100000")
    @Min(0)
    @Max(100_000)
    private int offset = 0;

    @Schema(description = "Maximum number of records to return", example = "20", defaultValue = "20", minimum = "1", maximum = "100")
    @Min(1)
    @Max(100)
    private int limit = 20;
}