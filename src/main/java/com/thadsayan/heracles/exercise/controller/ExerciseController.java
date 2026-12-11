package com.thadsayan.heracles.exercise.controller;

import com.thadsayan.heracles.common.response.OffsetResponse;
import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import com.thadsayan.heracles.exercise.dto.PaginationRequest;
import com.thadsayan.heracles.exercise.service.ExerciseService;
import com.thadsayan.heracles.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/exercises", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Exercises", description = "Create, fetch and delete exercises")
@SecurityRequirement(name = "bearerAuth")
public class ExerciseController {

    private final ExerciseService exerciseService;

    @Operation(
            operationId = "getExerciseById",
            summary = "Get exercise by ID",
            description = "Returns a single exercise"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ExerciseDTO> getExerciseById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(exerciseService.getExerciseById(id, user.getId()));
    }

    @Operation(
            operationId = "createExercise",
            summary = "Create exercise",
            description = "Create a new Exercise"
    )
    @ApiResponse(responseCode = "201", description = "Exercise created",
            headers = @Header(name = "Location", description = "URL of the newly created exercise", schema = @Schema(type = "string", format = "uri")))
    @PostMapping
    public ResponseEntity<ExerciseDTO> createExercise(
            @Valid @RequestBody CreateExerciseRequest createExerciseRequest,
            @AuthenticationPrincipal UserPrincipal user) {

        ExerciseDTO createdExercise = exerciseService.createExercise(createExerciseRequest, user.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdExercise.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(createdExercise);
    }

    @Operation(
            operationId = "getPublicExercises",
            summary = "Get public exercises",
            description = "Returns a List of all default Exercises"
    )
    @GetMapping("/public")
    public ResponseEntity<OffsetResponse<ExerciseDTO>> getAllPublicExercises(
            @ParameterObject @Valid @ModelAttribute PaginationRequest pagination
    ) {
        OffsetResponse<ExerciseDTO> exercises = exerciseService.getAllPublicExercises(pagination.getOffset(), pagination.getLimit());
        return ResponseEntity.ok(exercises);
    }

    @Operation(operationId = "deleteExercise",
            summary = "Delete custom exercise",
            description = "Deletes a custom exercise owned by the user. If it is used in workout history it is soft deleted instead. Presets can't be deleted.")
    @ApiResponse(responseCode = "204", description = "Exercise deleted or soft-deleted")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExercise(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {
        exerciseService.deleteExercise(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
