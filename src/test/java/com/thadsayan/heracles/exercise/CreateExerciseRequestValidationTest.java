package com.thadsayan.heracles.exercise;

import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateExerciseRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private CreateExerciseRequest.CreateExerciseRequestBuilder validRequest() {
        return CreateExerciseRequest.builder()
                .name("Incline Dumbbell Press")
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .equipment(Equipment.DUMBBELL)
                .secondaryMuscleGroups(List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS));
    }

    private boolean hasViolation(Set<ConstraintViolation<CreateExerciseRequest>> violations, String message) {
        return violations.stream().anyMatch(v -> v.getMessage().equals(message));
    }

    @Test
    void validate_whenPrimaryAndSecondaryAreValid_shouldHaveNoViolations() {
        assertTrue(validator.validate(validRequest().build()).isEmpty());
    }

    @Test
    void validate_whenSecondaryIsNull_shouldBeValidAndExposeEmptyList() {
        CreateExerciseRequest request = validRequest().secondaryMuscleGroups(null).build();

        assertTrue(validator.validate(request).isEmpty());
        assertEquals(List.of(), request.getSecondaryMuscleGroups());
    }

    @Test
    void validate_whenPrimaryIsNull_shouldFail() {
        CreateExerciseRequest request = validRequest().primaryMuscleGroups(null).build();

        assertTrue(hasViolation(validator.validate(request),
                "Exercise must have at least one primary muscle group"));
    }

    @Test
    void validate_whenPrimaryIsEmpty_shouldFail() {
        CreateExerciseRequest request = validRequest().primaryMuscleGroups(List.of()).build();

        assertTrue(hasViolation(validator.validate(request),
                "Exercise must have at least one primary muscle group"));
    }

    @Test
    void validate_whenPrimaryContainsNullElement_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .primaryMuscleGroups(Arrays.asList(MuscleGroup.CHEST, null))
                .build();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validate_whenTooManyPrimaryMuscleGroups_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .primaryMuscleGroups(List.of(
                        MuscleGroup.CHEST, MuscleGroup.LATS, MuscleGroup.BICEPS,
                        MuscleGroup.TRICEPS, MuscleGroup.QUADRICEPS, MuscleGroup.CALVES))
                .secondaryMuscleGroups(List.of())
                .build();

        assertTrue(hasViolation(validator.validate(request), "At most 5 primary muscle groups"));
    }

    @Test
    void validate_whenTooManySecondaryMuscleGroups_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .secondaryMuscleGroups(List.of(
                        MuscleGroup.LATS, MuscleGroup.BICEPS, MuscleGroup.TRICEPS,
                        MuscleGroup.QUADRICEPS, MuscleGroup.CALVES, MuscleGroup.NECK))
                .build();

        assertTrue(hasViolation(validator.validate(request), "At most 5 secondary muscle groups"));
    }

    @Test
    void validate_whenDuplicateInPrimary_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST, MuscleGroup.CHEST))
                .build();

        assertTrue(hasViolation(validator.validate(request),
                "Muscle groups must be unique and can't be both primary and secondary"));
    }

    @Test
    void validate_whenDuplicateInSecondary_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .secondaryMuscleGroups(List.of(MuscleGroup.TRICEPS, MuscleGroup.TRICEPS))
                .build();

        assertTrue(hasViolation(validator.validate(request),
                "Muscle groups must be unique and can't be both primary and secondary"));
    }

    @Test
    void validate_whenSameMuscleIsPrimaryAndSecondary_shouldFail() {
        CreateExerciseRequest request = validRequest()
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .secondaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .build();

        assertTrue(hasViolation(validator.validate(request),
                "Muscle groups must be unique and can't be both primary and secondary"));
    }
}