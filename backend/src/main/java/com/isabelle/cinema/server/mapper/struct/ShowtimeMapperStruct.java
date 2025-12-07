package com.isabelle.cinema.server.mapper.struct;

import com.isabelle.cinema.pojo.dto.ShowtimeDTO;
import com.isabelle.cinema.pojo.entity.ShowtimeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ShowtimeMapperStruct {
    // create an instance of the mapper
    ShowtimeMapperStruct INSTANCE = Mappers.getMapper(ShowtimeMapperStruct.class);

    // map showtime entity to showtime dto
    ShowtimeDTO toDTO(ShowtimeEntity showtimeEntity);

    // map showtime entity list to showtime dto list
    List<ShowtimeDTO> toDTOList(List<ShowtimeEntity> showtimeEntities);

    // map showtime dto to showtime entity
    ShowtimeEntity toEntity(ShowtimeDTO showtimeDTO);
}
