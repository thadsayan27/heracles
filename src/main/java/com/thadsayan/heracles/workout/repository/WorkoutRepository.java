package com.thadsayan.heracles.workout.repository;

import com.thadsayan.heracles.workout.model.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, UUID> {
    Optional<Workout> findByIdAndUser_Id(UUID id, UUID userId);

    Page<Workout> findAllByUser_Id(UUID userId, Pageable pageable);

    Page<Workout> findWorkoutsByUser_IdAndPerformedAtBetween(
            UUID userId, Instant performedAtAfter,
            Instant performedAtBefore, Pageable pageable
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            DELETE FROM Workout w
            WHERE w.id = :workoutId AND
            w.user.id = :userId""")
    int deleteByIdAndUserId(@Param("workoutId") UUID workoutId, @Param("userId") UUID userId);
}
