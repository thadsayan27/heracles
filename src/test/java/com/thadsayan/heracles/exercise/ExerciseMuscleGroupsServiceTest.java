package com.thadsayan.heracles.exercise;

import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import com.thadsayan.heracles.exercise.dto.FilterRequest;
import com.thadsayan.heracles.common.pagination.OffsetPaginationRequest;
import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import com.thadsayan.heracles.exercise.model.Exercise;
import com.thadsayan.heracles.exercise.repository.ExerciseRepository;
import com.thadsayan.heracles.exercise.service.ExerciseService;
import com.thadsayan.heracles.common.exception.ConflictException;
import com.thadsayan.heracles.testsupport.ContainersConfig;
import com.thadsayan.heracles.user.enums.Role;
import com.thadsayan.heracles.user.model.User;
import com.thadsayan.heracles.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Import(ContainersConfig.class)
@Transactional
class ExerciseMuscleGroupsServiceTest {

    @Autowired
    private ExerciseService exerciseService;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {
        exerciseRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        user = userRepository.save(User.builder()
                .email("test@test.com")
                .username("user")
                .role(Role.USER)
                .passwordHash("hash")
                .build());
    }

    private long countMuscleRows(UUID exerciseId) {
        return ((Number) entityManager
                .createNativeQuery("SELECT count(*) FROM exercise_muscle_groups WHERE exercise_id = :id")
                .setParameter("id", exerciseId)
                .getSingleResult()).longValue();
    }

    private long countAllMuscleRows() {
        return ((Number) entityManager
                .createNativeQuery("SELECT count(*) FROM exercise_muscle_groups")
                .getSingleResult()).longValue();
    }

    private ExerciseDTO create(String name, List<MuscleGroup> primary, List<MuscleGroup> secondary) {
        return exerciseService.createExercise(CreateExerciseRequest.builder()
                .name(name)
                .primaryMuscleGroups(primary)
                .equipment(Equipment.BODY_WEIGHT)
                .secondaryMuscleGroups(secondary)
                .build(), user.getId());
    }

    @Test
    void createExercise_withPrimaryAndSecondary_shouldPersistBoth() {
        ExerciseDTO dto = create("Incline Dumbbell Press",
                List.of(MuscleGroup.CHEST),
                List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS));

        assertEquals(List.of(MuscleGroup.CHEST), dto.getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS), dto.getSecondaryMuscleGroups());

        entityManager.flush();
        entityManager.clear();   // the reload below must come from the database

        Exercise reloaded = exerciseRepository.findByIdAndUserId(dto.getId(), user.getId()).orElseThrow();
        assertEquals(List.of(MuscleGroup.CHEST), reloaded.getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS), reloaded.getSecondaryMuscleGroups());
        assertEquals(3, countMuscleRows(dto.getId()));
    }

    @Test
    void createExercise_withoutSecondary_shouldPersistOnlyPrimary() {
        ExerciseDTO dto = exerciseService.createExercise(CreateExerciseRequest.builder()
                .name("Push Up")
                .primaryMuscleGroups(List.of(MuscleGroup.CHEST))
                .equipment(Equipment.BODY_WEIGHT)
                .build(), user.getId());

        entityManager.flush();
        entityManager.clear();

        Exercise reloaded = exerciseRepository.findByIdAndUserId(dto.getId(), user.getId()).orElseThrow();
        assertEquals(List.of(MuscleGroup.CHEST), reloaded.getPrimaryMuscleGroups());
        assertTrue(reloaded.getSecondaryMuscleGroups().isEmpty());
        assertEquals(1, countMuscleRows(dto.getId()));
    }

    @Test
    void createExercise_whenNameAlreadyExists_shouldThrowAndNotAssignMuscleGroups() {
        create("Push Up", List.of(MuscleGroup.CHEST), List.of());
        entityManager.flush();

        assertThrows(ConflictException.class,
                () -> create("push up", List.of(MuscleGroup.TRICEPS), List.of(MuscleGroup.SHOULDERS)));

        entityManager.flush();
        assertEquals(1, exerciseRepository.count());
        assertEquals(1, countAllMuscleRows());
    }

    @Test
    void getAllCustomExercises_shouldReturnEachExerciseWithItsOwnMuscleGroups() {
        create("Bench Press", List.of(MuscleGroup.CHEST), List.of(MuscleGroup.TRICEPS));
        create("Squat", List.of(MuscleGroup.QUADRICEPS, MuscleGroup.GLUTES), List.of(MuscleGroup.HAMSTRINGS));
        entityManager.flush();
        entityManager.clear();


        Map<String, ExerciseDTO> byName = exerciseService.getAllExercises(user.getId(),new OffsetPaginationRequest(),new FilterRequest("",Set.of(),Set.of())).items().stream()
                .collect(Collectors.toMap(ExerciseDTO::getName, Function.identity()));

        assertEquals(2, byName.size());
        assertEquals(List.of(MuscleGroup.CHEST), byName.get("Bench Press").getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.TRICEPS), byName.get("Bench Press").getSecondaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.GLUTES, MuscleGroup.QUADRICEPS), byName.get("Squat").getPrimaryMuscleGroups());
        assertEquals(List.of(MuscleGroup.HAMSTRINGS), byName.get("Squat").getSecondaryMuscleGroups());
    }

    @Test
    void deleteExercise_whenUnused_shouldAlsoRemoveItsMuscleGroupRows() {
        ExerciseDTO dto = create("Push Up", List.of(MuscleGroup.CHEST), List.of(MuscleGroup.TRICEPS));
        entityManager.flush();
        assertEquals(2, countMuscleRows(dto.getId()));

        exerciseService.deleteExercise(dto.getId(), user.getId());

        assertTrue(exerciseRepository.findById(dto.getId()).isEmpty());
        assertEquals(0, countMuscleRows(dto.getId()));
    }

    @Test
    void softDelete_shouldKeepMuscleGroupsAndHideExerciseFromList() {
        ExerciseDTO dto = create("Push Up", List.of(MuscleGroup.CHEST), List.of(MuscleGroup.TRICEPS));
        entityManager.flush();

        int updated = exerciseRepository.softDeleteCustom(dto.getId(), user.getId(), Instant.now());

        assertEquals(1, updated);
        assertEquals(2, countMuscleRows(dto.getId()));
        assertTrue((exerciseService.getAllExercises(user.getId(),new OffsetPaginationRequest(),new FilterRequest("",Set.of(),Set.of()))).items().isEmpty());
    }
}