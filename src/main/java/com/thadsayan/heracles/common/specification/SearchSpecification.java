package com.thadsayan.heracles.common.specification;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.Arrays;
import java.util.Locale;

public class SearchSpecification {

    public static <T> Specification<T> search(
            String keyword, String... fields) {

        return (root, query, cb) -> {

            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String[] words = keyword.trim()
                    .toLowerCase(Locale.ROOT)
                    .split("\\s+");

            Predicate[] predicates = Arrays.stream(words)
                    .map(word -> {

                        String pattern = "%" + escape(word) + "%";

                        return cb.or(
                                Arrays.stream(fields)
                                        .map(field -> cb.like(
                                                cb.lower(root.<String>get(field)),
                                                pattern,
                                                '\\'
                                        ))
                                        .toArray(Predicate[]::new)
                        );
                    })
                    .toArray(Predicate[]::new);

            return cb.and(predicates);
        };
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}