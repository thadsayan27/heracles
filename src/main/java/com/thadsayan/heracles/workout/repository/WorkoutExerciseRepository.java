package com.thadsayan.heracles.workout.repository;

import com.thadsayan.heracles.workout.model.WorkoutExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, UUID> {

    @Query("""
            SELECT we
            FROM WorkoutExercise we
            JOIN we.workout w
            WHERE we.exercise.id = :exerciseId
              AND w.user.id = :userId
            ORDER BY w.workoutNum, we.exerciseNum
            """)
    List<WorkoutExercise> findAllByExerciseIdAndUserId(
            @Param("exerciseId") UUID exerciseId,
            @Param("userId") UUID userId
    );

    @Query("""
            SELECT we
            FROM WorkoutExercise we
            JOIN we.workout w
            WHERE w.user.id = :userId
              AND w.performedAt > :performedAfter
            ORDER BY w.performedAt, we.exerciseNum
            """)
    List<WorkoutExercise> findAllByUserIdPerformedAfter(
            @Param("userId") UUID userId,
            @Param("performedAfter") Instant performedAfter);

    @Query("""
            SELECT we.exerciseNum
            FROM WorkoutExercise we
            WHERE we.id = :workoutExerciseId
              AND we.workout.id = :workoutId
              AND we.workout.user.id = :userId
            """)
    Optional<Integer> findExerciseNumOwnedBy(
            @Param("workoutExerciseId") UUID workoutExerciseId,
            @Param("workoutId") UUID workoutId,
            @Param("userId") UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM WorkoutExercise we WHERE we.id = :workoutExerciseId")
    int deleteByIdDirect(@Param("workoutExerciseId") UUID workoutExerciseId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE WorkoutExercise we
            SET we.exerciseNum = we.exerciseNum - 1
            WHERE we.workout.id = :workoutId
              AND we.exerciseNum > :deletedExerciseNum
            """)
    int shiftExerciseNumsDown(@Param("workoutId") UUID workoutId,
                              @Param("deletedExerciseNum") int deletedExerciseNum);
}
