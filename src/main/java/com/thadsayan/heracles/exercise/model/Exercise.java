package com.thadsayan.heracles.exercise.model;

import com.thadsayan.heracles.exercise.enums.Equipment;
import com.thadsayan.heracles.exercise.enums.ExerciseType;
import com.thadsayan.heracles.exercise.enums.MuscleGroup;
import com.thadsayan.heracles.exercise.enums.MuscleRole;
import com.thadsayan.heracles.user.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exercises")
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "exercise_type", nullable = false)
    private ExerciseType exerciseType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "equipment", nullable = false)
    private Equipment equipment;

    @AssertTrue(message = "User is required unless exercise type is PRESET")
    public boolean isUserValidForExerciseType() {
        return exerciseType == ExerciseType.PRESET || user != null;
    }

    @ElementCollection
    @CollectionTable(name = "exercise_muscle_groups", joinColumns = @JoinColumn(name = "exercise_id"))
    @BatchSize(size = 50)
    @Builder.Default
    private Set<ExerciseMuscle> muscleGroups = new HashSet<>();

    public List<MuscleGroup> getPrimaryMuscleGroups() {
        return musclesWithRole(MuscleRole.PRIMARY);
    }

    public List<MuscleGroup> getSecondaryMuscleGroups() {
        return musclesWithRole(MuscleRole.SECONDARY);
    }
    
    public void assignMuscleGroups(Collection<MuscleGroup> primary, Collection<MuscleGroup> secondary) {
        muscleGroups.clear();
        primary.forEach(m -> muscleGroups.add(new ExerciseMuscle(m, MuscleRole.PRIMARY)));
        secondary.stream()
                .filter(m -> !primary.contains(m))
                .forEach(m -> muscleGroups.add(new ExerciseMuscle(m, MuscleRole.SECONDARY)));
    }

    private List<MuscleGroup> musclesWithRole(MuscleRole role) {
        return muscleGroups.stream()
                .filter(m -> m.getRole() == role)
                .map(ExerciseMuscle::getMuscleGroup)
                .sorted()
                .toList();
    }
}
