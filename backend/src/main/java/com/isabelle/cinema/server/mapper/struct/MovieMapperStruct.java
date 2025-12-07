package com.isabelle.cinema.server.mapper.struct;


import com.isabelle.cinema.pojo.dto.MovieDTO;
import com.isabelle.cinema.pojo.entity.MovieEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MovieMapperStruct {

    // create an instance of the mapper
    MovieMapperStruct INSTANCE = Mappers.getMapper(MovieMapperStruct.class);

    // map movie entity to movie dto
    MovieDTO toDTO(MovieEntity movieEntity);

    // map movie entity list to movie dto list
    List<MovieDTO> toDTOList(List<MovieEntity> movies);

    // map movie dto to movie entity
    MovieEntity toEntity(MovieDTO movieDTO);
}
