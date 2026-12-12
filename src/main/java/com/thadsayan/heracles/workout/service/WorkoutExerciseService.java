package com.thadsayan.heracles.workout.service;

import com.thadsayan.heracles.exercise.service.ExerciseService;
import com.thadsayan.heracles.common.exception.NotFoundException;
import com.thadsayan.heracles.workout.dto.WorkoutExerciseDTO;
import com.thadsayan.heracles.workout.mapper.WorkoutMapper;
import com.thadsayan.heracles.workout.model.Workout;
import com.thadsayan.heracles.workout.model.WorkoutExercise;
import com.thadsayan.heracles.workout.repository.WorkoutExerciseRepository;
import com.thadsayan.heracles.workout.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutExerciseService {

    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutRepository workoutRepository;
    private final ExerciseService exerciseService;
    private final WorkoutMapper workoutMapper;

    @Transactional(readOnly = true)
    public List<WorkoutExerciseDTO> getWorkoutExercisesByExerciseId(UUID exerciseId, UUID userId) {
        if(!exerciseService.canAccess(exerciseId, userId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return workoutMapper.toWorkoutExerciseDTOList(workoutExerciseRepository.findAllByExerciseIdAndUserId(exerciseId,userId));
    }


    @Transactional(readOnly = true)
    public List<WorkoutExerciseDTO> findExercisesPerformedAfter(UUID userId, Instant performedAfter) {
        return workoutMapper.toWorkoutExerciseDTOList(
                workoutExerciseRepository.findAllByUserIdPerformedAfter(userId, performedAfter));
    }

    @Transactional
    public void deleteWorkoutExercise(UUID workoutId, UUID workoutExerciseId, UUID userId) {
        int exerciseNum = workoutExerciseRepository
                .findExerciseNumOwnedBy(workoutExerciseId, workoutId, userId)
                .orElseThrow(() -> new NotFoundException("Workout exercise not found"));

        workoutExerciseRepository.deleteByIdDirect(workoutExerciseId);
        workoutExerciseRepository.shiftExerciseNumsDown(workoutId, exerciseNum);
    }

    @Transactional
    public void deleteSet(UUID workoutId, UUID weId, UUID setId, UUID userId) {
        Workout w = workoutRepository.findByIdAndUser_Id(workoutId, userId)
                .orElseThrow(() -> new NotFoundException("Workout not found"));
        WorkoutExercise we = w.getExercises().stream()
                .filter(x -> x.getId().equals(weId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Workout exercise not found"));
        if (!we.getSets().removeIf(s -> s.getId().equals(setId)))
            throw new NotFoundException("Set not found");
    }
}
