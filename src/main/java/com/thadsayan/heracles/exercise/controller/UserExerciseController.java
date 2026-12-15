package com.thadsayan.heracles.exercise.controller;

import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import com.thadsayan.heracles.exercise.dto.FilterRequest;
import com.thadsayan.heracles.common.pagination.OffsetPaginationRequest;
import com.thadsayan.heracles.exercise.service.ExerciseService;
import com.thadsayan.heracles.security.user.UserPrincipal;
import com.thadsayan.heracles.common.response.OffsetResponse;
import com.thadsayan.heracles.workout.dto.WorkoutExerciseDTO;
import com.thadsayan.heracles.workout.service.WorkoutExerciseService;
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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/me/exercises", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "User Exercises", description = "Fetch user specific exercises and performed exercises")
@SecurityRequirement(name = "bearerAuth")
public class UserExerciseController {

    private final ExerciseService exerciseService;
    private final WorkoutExerciseService workoutExerciseService;

    @Operation(
            operationId = "getExercises",
            summary = "Get all exercises",
            description = "Fetch all available exercises. This endpoint supports pagination and filtering by muscle groups and equipment"
    )
    @GetMapping
    public ResponseEntity<OffsetResponse<ExerciseDTO>> getAllExercises(
            @AuthenticationPrincipal UserPrincipal user,
            @ParameterObject @Valid @ModelAttribute OffsetPaginationRequest pagination,
            @ParameterObject @Valid @ModelAttribute FilterRequest filter) {
        OffsetResponse<ExerciseDTO> exercises = exerciseService.getAllExercises(user.getId(), pagination, filter);
        return ResponseEntity.ok(exercises);
    }

    @Operation(
            operationId = "getPerformedExercise",
            summary = "Get performed exercise",
            description = "Fetch all the performed exercises for a given exercise"
    )
    @GetMapping("/{id}/workout_exercises")
    public ResponseEntity<List<WorkoutExerciseDTO>> getWorkoutExercises(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(
                workoutExerciseService.getWorkoutExercisesByExerciseId(id,user.getId())
        );
    }

    @Operation(
            operationId = "getExercisesPerformedAfter",
            summary = "Get exercises performed after a date",
            description = "Fetch all Exercises that have been performed after the given date"
    )
    @GetMapping("/workout_exercises/performed")
    public ResponseEntity<List<WorkoutExerciseDTO>> getWorkoutExercisesPerformedAfter(
            @Parameter(description = "Inclusive UTC start instant in ISO-8601 format", example = "2026-07-01T00:00:00Z")
            @RequestParam Instant after,
            @AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(
                workoutExerciseService.findExercisesPerformedAfter(user.getId(),after)
        );
    }
}
