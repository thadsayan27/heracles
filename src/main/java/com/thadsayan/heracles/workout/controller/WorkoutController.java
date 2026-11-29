package com.thadsayan.heracles.workout.controller;

import com.thadsayan.heracles.security.user.UserPrincipal;
import com.thadsayan.heracles.workout.service.WorkoutExerciseService;
import com.thadsayan.heracles.workout.service.WorkoutService;
import com.thadsayan.heracles.workout.dto.CreateWorkoutRequest;
import com.thadsayan.heracles.workout.dto.WorkoutDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/workouts", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Workouts", description = "Create, fetch and delete workouts")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutController {
    private final WorkoutService workoutService;
    private final WorkoutExerciseService workoutExerciseService;


    @Operation(
            summary = "Get workout by ID",
            description = "Returns a single workout owned by the user"
    )
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutDTO> getWorkoutById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(workoutService.getWorkoutById(id,user.getId()));

    }

    @Operation(
            summary = "Create workout",
            description = "Create a workout with exercises and sets"
    )
    @PostMapping
    public ResponseEntity<WorkoutDTO> createWorkout(
            @Valid @RequestBody CreateWorkoutRequest createWorkoutRequest,
            @AuthenticationPrincipal UserPrincipal user) {

        WorkoutDTO createdWorkout = workoutService.createWorkout(createWorkoutRequest, user.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdWorkout.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(createdWorkout);
    }

    @Operation(
            summary = "Delete workout",
            description = "Delete a workout owned by the user"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkout(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {
        workoutService.deleteWorkout(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete an exercise within a workout",
            description = "Delete an exercise for a given Workout ID and Exercise ID"
    )
    @DeleteMapping("/{workoutId}/exercises/{workoutExerciseId}")
    public ResponseEntity<Void> deleteWorkoutExercise(
            @PathVariable UUID workoutId,
            @PathVariable UUID workoutExerciseId,
            @AuthenticationPrincipal UserPrincipal user) {
        workoutExerciseService.deleteWorkoutExercise(workoutId, workoutExerciseId, user.getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete a set within a workout",
            description = "Delete a set for a given Workout ID, Exercise ID, and Set ID"
    )
    @DeleteMapping("/{workoutId}/exercises/{workoutExerciseId}/sets/{setId}")
    public ResponseEntity<Void> deleteWorkoutSet(
            @PathVariable UUID workoutId,
            @PathVariable UUID workoutExerciseId,
            @PathVariable UUID setId,
            @AuthenticationPrincipal UserPrincipal user) {
        workoutExerciseService.deleteSet(workoutId, workoutExerciseId, setId, user.getId());
        return ResponseEntity.noContent().build();
    }
}
