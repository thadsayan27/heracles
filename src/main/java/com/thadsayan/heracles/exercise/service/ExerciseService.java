package com.thadsayan.heracles.exercise.service;


import com.thadsayan.heracles.common.specification.SearchSpecification;
import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import com.thadsayan.heracles.exercise.dto.FilterRequest;
import com.thadsayan.heracles.common.pagination.OffsetPaginationRequest;
import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.mapper.ExerciseMapper;
import com.thadsayan.heracles.exercise.model.Exercise;
import com.thadsayan.heracles.exercise.repository.ExerciseRepository;
import com.thadsayan.heracles.common.exception.ConflictException;
import com.thadsayan.heracles.common.exception.NotFoundException;
import com.thadsayan.heracles.common.pagination.OffsetPagination;
import com.thadsayan.heracles.common.response.OffsetResponse;
import com.thadsayan.heracles.exercise.repository.ExerciseSpecification;
import com.thadsayan.heracles.user.model.User;
import com.thadsayan.heracles.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final ExerciseMapper exerciseMapper;
    private final UserRepository userRepository;

    private final Sort DEFAULT_SORT =
            Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id"));

    @Transactional(readOnly = true)
    public ExerciseDTO getExerciseById(UUID id, UUID userId) {
        return exerciseRepository.findByIdAndUserId(id, userId)
                .map(exerciseMapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Workout not found"));
    }

    @Transactional(readOnly = true)
    public OffsetResponse<ExerciseDTO> getAllExercises(UUID userId, OffsetPaginationRequest pagination, FilterRequest filter) {
        Pageable pageable = new OffsetPagination(pagination.getOffset(), pagination.getLimit(), DEFAULT_SORT);

        Specification<Exercise> specification =
                ExerciseSpecification.accessibleBy(userId)
                        .and(ExerciseSpecification.notDeleted())
                        .and(ExerciseSpecification.filter(filter))
                        .and(SearchSpecification.search(filter.search(),"name"));

        Page<ExerciseDTO> page = exerciseRepository
                .findAll(specification, pageable)
                .map(exerciseMapper::toDTO);
        return OffsetResponse.from(page, pageable);
    }

    @Transactional(readOnly = true)
    public OffsetResponse<ExerciseDTO> getAllPublicExercises(long offset, int limit) {
        Pageable pageable = new OffsetPagination(offset, limit, DEFAULT_SORT);
        Page<ExerciseDTO> page = exerciseRepository
                .findAllByExerciseType(ExerciseType.PRESET, pageable)
                .map(exerciseMapper::toDTO);
        return OffsetResponse.from(page, pageable);
    }

    @Transactional
    public ExerciseDTO createExercise(CreateExerciseRequest createExerciseRequest, UUID userId) {
        if (exerciseRepository.existsByNameIgnoreCaseAndUserIdAndDeletedAtIsNull(
                createExerciseRequest.getName(), userId))
            throw new ConflictException("Exercise already exists");

        Exercise exercise = exerciseMapper.toEntity(createExerciseRequest);
        exercise.assignMuscleGroups(
                createExerciseRequest.getPrimaryMuscleGroups(),
                createExerciseRequest.getSecondaryMuscleGroups());

        User user = userRepository.getReferenceById(userId);
        exercise.setUser(user);
        exercise.setExerciseType(ExerciseType.CUSTOM);

        return exerciseMapper.toDTO(exerciseRepository.save(exercise));
    }

    @Transactional
    public void deleteExercise(UUID id, UUID userId) {
        if (exerciseRepository.deleteCustomIfUnused(id, userId) > 0)
            return;
        if (exerciseRepository.softDeleteCustom(id, userId, Instant.now()) == 0)
            throw new NotFoundException("Exercise not found");
    }

    public boolean canAccess(UUID id, UUID userId) {
        return exerciseRepository.canAccess(id, userId);
    }
}
