package com.thadsayan.heracles.exercise.mapper;


import com.thadsayan.heracles.exercise.model.Exercise;
import com.thadsayan.heracles.exercise.dto.CreateExerciseRequest;
import com.thadsayan.heracles.exercise.dto.ExerciseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExerciseMapper {

    ExerciseDTO toDTO(Exercise exercise);
    List<ExerciseDTO> toDTOList(List<Exercise> exercises);

    @Mapping(target = "muscleGroups", ignore = true)
    Exercise toEntity(CreateExerciseRequest createExerciseRequest);
}
