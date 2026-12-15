package com.thadsayan.heracles.workout.controller;

import com.thadsayan.heracles.common.pagination.OffsetPaginationRequest;
import com.thadsayan.heracles.common.response.OffsetResponse;
import com.thadsayan.heracles.security.user.UserPrincipal;
import com.thadsayan.heracles.common.exception.BadRequestException;
import com.thadsayan.heracles.workout.dto.WorkoutDTO;
import com.thadsayan.heracles.workout.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springdoc.core.annotations.ParameterObject;

import java.time.Instant;

@RestController
@RequestMapping(path = "/api/me/workouts", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "User Workouts", description = "Fetch user specific workouts and performed workouts")
@SecurityRequirement(name = "bearerAuth")
public class UserWorkoutController {

    private final WorkoutService workoutService;

    @Operation(
            operationId = "getPerformedWorkouts",
            summary = "Get all performed workouts",
            description = "Returns all the workouts that have been performed by the user"
    )
    @GetMapping("/all")
    public ResponseEntity<OffsetResponse<WorkoutDTO>> getWorkoutByUserId(
            @AuthenticationPrincipal UserPrincipal user,
            @ParameterObject @Valid @ModelAttribute OffsetPaginationRequest pagination
            ) {
        return ResponseEntity.ok(
                workoutService.getAllWorkoutsByUserId(
                        user.getId(),
                        pagination.getOffset(),
                        pagination.getLimit()
                )
        );
    }

    @Operation(
            operationId = "getWorkoutsBetweenDates",
            summary = "Get workouts between two dates",
            description = "Returns all the workouts that have been performed by the user between two dates"
    )
    @GetMapping("/performed")
    public ResponseEntity<OffsetResponse<WorkoutDTO>> getWorkoutsBetween(
            @AuthenticationPrincipal UserPrincipal user,
            @Parameter(description = "Inclusive UTC start instant in ISO-8601 format", example = "2026-07-01T00:00:00Z")
            @RequestParam Instant from,
            @Parameter(description = "Exclusive UTC end instant in ISO-8601 format; must be after 'from'", example = "2026-08-01T00:00:00Z")
            @RequestParam Instant to,
            @ParameterObject @Valid @ModelAttribute OffsetPaginationRequest pagination
    ) {
        if (!from.isBefore(to))
            throw new BadRequestException(
                    "Invalid time range: 'from' must be before 'to'"
            );

        return ResponseEntity.ok(
                workoutService.getWorkoutsByPerformedAtBetween(
                        user.getId(),
                        from,
                        to,
                        pagination.getOffset(),
                        pagination.getLimit()
                )
        );
    }
}
