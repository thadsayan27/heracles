package com.thadsayan.heracles.exercise;

import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import com.thadsayan.heracles.exercise.model.Exercise;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExerciseMuscleGroupsTest {

    private Exercise newExercise() {
        return Exercise.builder()
                .name("Bench Press")
                .exerciseType(ExerciseType.PRESET)
                .build();
    }

    @Test
    void newExercise_shouldHaveNoMuscleGroups() {
        Exercise exercise = newExercise();

        assertTrue(exercise.getPrimaryMuscleGroups().isEmpty());
        assertTrue(exercise.getSecondaryMuscleGroups().isEmpty());
    }

    @Test
    void assignMuscleGroups_whenPrimaryAndSecondary_shouldSplitByRole() {
        Exercise exercise = newExercise();

        exercise.assignMuscleGroups(
                List.of(MuscleGroup.CHEST),
                List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS));

        assertEquals(List.of(MuscleGroup.CHEST), exercise.getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS), exercise.getSecondaryMuscleGroups());
        assertEquals(3, exercise.getMuscleGroups().size());
    }

    @Test
    void assignMuscleGroups_whenOnlyPrimary_shouldLeaveSecondaryEmpty() {
        Exercise exercise = newExercise();

        exercise.assignMuscleGroups(List.of(MuscleGroup.LATS, MuscleGroup.BICEPS), List.of());

        assertEquals(List.of(MuscleGroup.BICEPS, MuscleGroup.LATS), exercise.getPrimaryMuscleGroups());
        assertTrue(exercise.getSecondaryMuscleGroups().isEmpty());
    }

    @Test
    void assignMuscleGroups_whenMuscleInBothLists_shouldKeepItAsPrimaryOnly() {
        Exercise exercise = newExercise();

        exercise.assignMuscleGroups(
                List.of(MuscleGroup.CHEST),
                List.of(MuscleGroup.CHEST, MuscleGroup.TRICEPS));

        assertEquals(List.of(MuscleGroup.CHEST), exercise.getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.TRICEPS), exercise.getSecondaryMuscleGroups());
        assertEquals(2, exercise.getMuscleGroups().size());
    }

    @Test
    void assignMuscleGroups_whenCalledAgain_shouldReplacePreviousMuscleGroups() {
        Exercise exercise = newExercise();
        exercise.assignMuscleGroups(List.of(MuscleGroup.CHEST), List.of(MuscleGroup.TRICEPS));

        exercise.assignMuscleGroups(List.of(MuscleGroup.QUADRICEPS), List.of());

        assertEquals(List.of(MuscleGroup.QUADRICEPS), exercise.getPrimaryMuscleGroups());
        assertTrue(exercise.getSecondaryMuscleGroups().isEmpty());
        assertEquals(1, exercise.getMuscleGroups().size());
    }

    @Test
    void assignMuscleGroups_whenDuplicateMuscles_shouldStoreEachOnce() {
        Exercise exercise = newExercise();

        exercise.assignMuscleGroups(List.of(MuscleGroup.CHEST, MuscleGroup.CHEST), List.of());

        assertEquals(List.of(MuscleGroup.CHEST), exercise.getPrimaryMuscleGroups());
    }

    @Test
    void getters_shouldReturnMusclesInEnumDeclarationOrder() {
        Exercise exercise = newExercise();

        exercise.assignMuscleGroups(
                List.of(MuscleGroup.TRICEPS, MuscleGroup.BICEPS, MuscleGroup.CHEST),
                List.of());

        assertEquals(
                List.of(MuscleGroup.BICEPS, MuscleGroup.CHEST, MuscleGroup.TRICEPS),
                exercise.getPrimaryMuscleGroups());
    }

    @Test
    void getters_shouldNotExposeInternalState() {
        Exercise exercise = newExercise();
        exercise.assignMuscleGroups(List.of(MuscleGroup.CHEST), List.of());

        assertThrows(UnsupportedOperationException.class,
                () -> exercise.getPrimaryMuscleGroups().add(MuscleGroup.NECK));
        assertEquals(List.of(MuscleGroup.CHEST), exercise.getPrimaryMuscleGroups());
    }
}