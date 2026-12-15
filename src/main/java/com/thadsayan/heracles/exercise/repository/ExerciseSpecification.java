package com.thadsayan.heracles.exercise.repository;

import com.thadsayan.heracles.exercise.dto.FilterRequest;
import com.thadsayan.heracles.exercise.model.Exercise;
import com.thadsayan.heracles.exercise.model.ExerciseMuscle;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ExerciseSpecification {

    public static Specification<Exercise> accessibleBy(UUID userId) {
        return (root, query, cb) -> cb.or(
                cb.isNull(root.get("user")),
                cb.equal(root.get("user").get("id"), userId)
        );
    }

    public static Specification<Exercise> notDeleted() {
        return (root, query, cb) ->
                cb.isNull(root.get("deletedAt"));
    }

    public static Specification<Exercise> filter(
            FilterRequest filter) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.equipments() != null
                    && !filter.equipments().isEmpty()) {

                predicates.add(
                        root.get("equipment")
                                .in(filter.equipments())
                );
            }

            if (filter.muscleGroups() != null
                    && !filter.muscleGroups().isEmpty()) {

                Join<Exercise, ExerciseMuscle> muscleJoin =
                        root.join("muscleGroups", JoinType.INNER);

                predicates.add(
                        muscleJoin.get("muscleGroup")
                                .in(filter.muscleGroups())
                );

                query.distinct(true);
            }

            return cb.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }
}