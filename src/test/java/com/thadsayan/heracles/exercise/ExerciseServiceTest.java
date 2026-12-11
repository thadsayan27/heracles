package com.thadsayan.heracles.exercise;

import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import com.thadsayan.heracles.exercise.dto.PaginationRequest;
import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import com.thadsayan.heracles.exercise.model.Exercise;
import com.thadsayan.heracles.exercise.repository.ExerciseRepository;
import com.thadsayan.heracles.exercise.service.ExerciseService;
import com.thadsayan.heracles.shared.exception.ConflictException;
import com.thadsayan.heracles.shared.response.OffsetResponse;
import com.thadsayan.heracles.testsupport.ContainersConfig;
import com.thadsayan.heracles.user.repository.UserRepository;
import com.thadsayan.heracles.user.enums.Role;
import com.thadsayan.heracles.user.model.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Import(ContainersConfig.class)
@Transactional
class ExerciseServiceTest {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExerciseService exerciseService;

    @Autowired
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {
        // Batch deletes run immediately. A plain deleteAll() would be flushed
        // after the new user's insert and could hit the unique email constraint.
        exerciseRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        user = userRepository.save(User.builder()
                .email("test@test.com")
                .username("user")
                .role(Role.USER)
                .passwordHash("hash")
                .build());
    }

    @Test
    void createExercise_whenCalled_shouldPersistExerciseForUser() {
        CreateExerciseRequest createExerciseRequest = CreateExerciseRequest.builder()
                .name("Push Up")
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .equipment(Equipment.BODY_WEIGHT)
                .build();

        ExerciseDTO exerciseDTO = exerciseService.createExercise(createExerciseRequest, user.getId());

        assertNotNull(exerciseDTO.getId());
        assertEquals("Push Up", exerciseDTO.getName());
        assertEquals(List.of(MuscleGroup.CHEST), exerciseDTO.getPrimaryMuscleGroups());
        assertTrue(exerciseDTO.getSecondaryMuscleGroups().isEmpty());

        entityManager.flush();
        entityManager.clear();   // force the reload below to come from the database

        Optional<Exercise> exercise = exerciseRepository.findByIdAndUserId(exerciseDTO.getId(), user.getId());

        assertTrue(exercise.isPresent());
        assertEquals("Push Up", exercise.get().getName());
        assertEquals(List.of(MuscleGroup.CHEST), exercise.get().getPrimaryMuscleGroups());
        assertTrue(exercise.get().getSecondaryMuscleGroups().isEmpty());
        assertEquals(exercise.get().getUser().getId(), user.getId());
        assertEquals(ExerciseType.CUSTOM, exercise.get().getExerciseType());
    }

    @Test
    void createExercise_whenCalled_withExistingNameForUser_shouldFail() {
        CreateExerciseRequest createExerciseRequest = CreateExerciseRequest.builder()
                .name("Push Up")
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .equipment(Equipment.BODY_WEIGHT)
                .build();

        exerciseService.createExercise(createExerciseRequest, user.getId());
        entityManager.flush();   // so the duplicate check can see the first exercise

        CreateExerciseRequest sameName = CreateExerciseRequest.builder()
                .name("Push Up")
                .equipment(Equipment.BODY_WEIGHT)
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .build();

        assertThrows(ConflictException.class, () ->
                exerciseService.createExercise(sameName, user.getId()));
    }

    @Test
    void getAllCustomExercises_whenCalled_shouldReturnAllCustomExercisesForUser() {
        CreateExerciseRequest createExerciseRequest1 = CreateExerciseRequest.builder()
                .name("Push Up")
                .equipment(Equipment.BODY_WEIGHT)
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .build();

        CreateExerciseRequest createExerciseRequest2 = CreateExerciseRequest.builder()
                .name("Pull Up")
                .equipment(Equipment.BODY_WEIGHT)
                .primaryMuscleGroups(List.of(MuscleGroup.UPPER_BACK))
                .build();

        exerciseService.createExercise(createExerciseRequest1, user.getId());
        exerciseService.createExercise(createExerciseRequest2, user.getId());
        entityManager.flush();
        entityManager.clear();

        OffsetResponse<ExerciseDTO> exercises = exerciseService.getAllCustomExercises(user.getId(),0,20);

        assertEquals(2, exercises.items().size());
    }

    @Test
    void getAllPublicExercises_whenCalled_shouldReturnAllPublicExercises() {
        Exercise presetExercise = Exercise.builder()
                .name("preset")
                .exerciseType(ExerciseType.PRESET)
                .equipment(Equipment.BODY_WEIGHT)
                .build();
        presetExercise.assignMuscleGroups(List.of(MuscleGroup.UPPER_BACK), List.of());

        Exercise presetExercise1 = Exercise.builder()
                .name("preset1")
                .exerciseType(ExerciseType.PRESET)
                .equipment(Equipment.BODY_WEIGHT)
                .build();
        presetExercise1.assignMuscleGroups(List.of(MuscleGroup.UPPER_BACK), List.of());

        exerciseRepository.saveAll(List.of(presetExercise, presetExercise1));
        entityManager.flush();
        entityManager.clear();

        OffsetResponse<ExerciseDTO> exercises = exerciseService.getAllPublicExercises(0,20);

        assertFalse(exercises.items().isEmpty());
        assertTrue(exercises.items().stream()
                .allMatch(e -> e.getPrimaryMuscleGroups().equals(List.of(MuscleGroup.UPPER_BACK))));
    }
}