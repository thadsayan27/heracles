package com.thadsayan.heracles.exercise.repository;

import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.model.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExerciseRepository extends
        JpaRepository<Exercise, UUID>,
        JpaSpecificationExecutor<Exercise> {
    boolean existsByNameIgnoreCaseAndUserIdAndDeletedAtIsNull(String name, UUID userId);  // was existsByNameIgnoreCaseAndUserId


    @Query("""
        SELECT e
        FROM Exercise e
        WHERE e.id = :exerciseId
            AND e.deletedAt IS NULL
          AND (
              e.exerciseType = PRESET
              OR e.user.id = :userId
          )
    """)
    Optional<Exercise> findByIdAndUserId(
            @Param("exerciseId") UUID exerciseId,
            @Param("userId") UUID userId
    );

    Page<Exercise> findAllByExerciseType(ExerciseType exerciseType, Pageable pageable);

    @Query("""
        SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END
        FROM Exercise e
        WHERE e.id = :exerciseId
          AND (
              e.exerciseType = PRESET
              OR e.user.id = :userId
          )
    """)
    boolean canAccess(@Param("exerciseId") UUID exerciseId, @Param("userId") UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
    DELETE FROM Exercise e
    WHERE e.id = :exerciseId
      AND e.user.id = :userId
      AND e.deletedAt IS NULL
      AND NOT EXISTS (SELECT 1 FROM WorkoutExercise we WHERE we.exercise.id = :exerciseId)
""")
    int deleteCustomIfUnused(@Param("exerciseId") UUID exerciseId, @Param("userId") UUID userId);


    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
    UPDATE Exercise e
    SET e.deletedAt = :deletedAt
    WHERE e.id = :exerciseId
      AND e.user.id = :userId
      AND e.deletedAt IS NULL
""")
    int softDeleteCustom(@Param("exerciseId") UUID exerciseId,
                         @Param("userId") UUID userId,
                         @Param("deletedAt") Instant deletedAt);
}
