package com.thadsayan.heracles.workout.service;

import com.thadsayan.heracles.exercise.repository.ExerciseRepository;
import com.thadsayan.heracles.common.exception.NotFoundException;
import com.thadsayan.heracles.user.repository.UserRepository;
import com.thadsayan.heracles.user.model.User;
import com.thadsayan.heracles.workout.dto.CreateWorkoutRequest;
import com.thadsayan.heracles.workout.dto.WorkoutDTO;
import com.thadsayan.heracles.workout.model.Workout;
import com.thadsayan.heracles.workout.mapper.WorkoutMapper;
import com.thadsayan.heracles.workout.model.WorkoutExercise;
import com.thadsayan.heracles.workout.repository.WorkoutRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;


    public WorkoutDTO getWorkoutById(UUID id, UUID userId) {
        return workoutRepository.findByIdAndUser_Id(id, userId)
                .map(workoutMapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Workout not found"));
    }
    public WorkoutDTO createWorkout(CreateWorkoutRequest createWorkoutRequest, UUID userId) {
        Workout workout = workoutMapper.toEntity(createWorkoutRequest);

        User user = userRepository.getReferenceById(userId);
        workout.setUser(user);

        for(int i = 0; i < workout.getExercises().size(); i++) {
            WorkoutExercise workoutExercise = workout.getExercises().get(i);
            workoutExercise.setExercise(exerciseRepository.findByIdAndUserId(
                    createWorkoutRequest.getExercises().get(i).getExerciseId(),
                    user.getId())
                    .orElseThrow(() -> new NotFoundException("Exercise not found"))
            );
        }

        return workoutMapper.toDTO(workoutRepository.save(workout));
    }

    public List<WorkoutDTO> getAllWorkoutsByUserId(UUID userId) {
        return workoutMapper.toWorkoutDTOList(workoutRepository.findAllByUser_Id(userId));
    }

    public List<WorkoutDTO> getWorkoutsByPerformedAtBetween(UUID userId, Instant performedAtAfter, Instant performedAtBefore) {
        return workoutMapper.toWorkoutDTOList(workoutRepository.findWorkoutsByUser_IdAndPerformedAtBetween(
                userId,
                performedAtAfter,
                performedAtBefore
        ));
    }

    @Transactional
    public void deleteWorkout(UUID id, UUID userId) {
        if (workoutRepository.deleteByIdAndUserId(id, userId) == 0)
            throw new NotFoundException("Workout not found");
    }
}
