package com.thadsayan.heracles.workout.service;

import com.thadsayan.heracles.common.exception.NotFoundException;
import com.thadsayan.heracles.common.pagination.OffsetBasedPageRequest;
import com.thadsayan.heracles.common.response.OffsetResponse;
import com.thadsayan.heracles.exercise.repository.ExerciseRepository;
import com.thadsayan.heracles.user.model.User;
import com.thadsayan.heracles.user.repository.UserRepository;
import com.thadsayan.heracles.workout.dto.CreateWorkoutRequest;
import com.thadsayan.heracles.workout.dto.WorkoutDTO;
import com.thadsayan.heracles.workout.mapper.WorkoutMapper;
import com.thadsayan.heracles.workout.model.Workout;
import com.thadsayan.heracles.workout.model.WorkoutExercise;
import com.thadsayan.heracles.workout.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    private final Sort DEFAULT_SORT =
            Sort.by(Sort.Order.desc("performedAt"), Sort.Order.desc("id"));



    @Transactional(readOnly = true)
    public WorkoutDTO getWorkoutById(UUID id, UUID userId) {
        return workoutRepository.findByIdAndUser_Id(id, userId)
                .map(workoutMapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Workout not found"));
    }

    @Transactional(readOnly = true)
    public WorkoutDTO createWorkout(CreateWorkoutRequest createWorkoutRequest, UUID userId) {
        Workout workout = workoutMapper.toEntity(createWorkoutRequest);

        User user = userRepository.getReferenceById(userId);
        workout.setUser(user);

        for (int i = 0; i < workout.getExercises().size(); i++) {
            WorkoutExercise workoutExercise = workout.getExercises().get(i);
            workoutExercise.setExercise(exerciseRepository.findByIdAndUserId(
                            createWorkoutRequest.getExercises().get(i).getExerciseId(),
                            user.getId())
                    .orElseThrow(() -> new NotFoundException("Exercise not found"))
            );
        }

        return workoutMapper.toDTO(workoutRepository.save(workout));
    }

    @Transactional(readOnly = true)
    public OffsetResponse<WorkoutDTO> getAllWorkoutsByUserId(UUID userId, long offset, int limit) {
        Pageable pageable = new OffsetBasedPageRequest(offset, limit, DEFAULT_SORT);
        Page<WorkoutDTO> page = workoutRepository
                .findAllByUser_Id(userId, pageable)
                .map(workoutMapper::toDTO);
        return OffsetResponse.from(page, pageable);
    }

    @Transactional(readOnly = true)
    public OffsetResponse<WorkoutDTO> getWorkoutsByPerformedAtBetween(
            UUID userId,
            Instant performedAtAfter,
            Instant performedAtBefore,
            int offset,
            int limit
    ) {
        Pageable pageable = new OffsetBasedPageRequest(offset, limit, DEFAULT_SORT);
        Page<WorkoutDTO> page = workoutRepository
                .findWorkoutsByUser_IdAndPerformedAtBetween(
                        userId,
                        performedAtAfter,
                        performedAtBefore,
                        pageable
                ).map(workoutMapper::toDTO);

        return OffsetResponse.from(page, pageable);
    }

    @Transactional
    public void deleteWorkout(UUID id, UUID userId) {
        if (workoutRepository.deleteByIdAndUserId(id, userId) == 0)
            throw new NotFoundException("Workout not found");
    }
}
