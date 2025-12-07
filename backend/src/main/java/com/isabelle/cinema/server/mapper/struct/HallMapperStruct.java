package com.isabelle.cinema.server.mapper.struct;

import com.isabelle.cinema.pojo.dto.HallDTO;
import com.isabelle.cinema.pojo.entity.HallEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HallMapperStruct {
    // create an instance of the mapper
    MovieMapperStruct INSTANCE = Mappers.getMapper(MovieMapperStruct.class);

    // map hall entity to hall dto
    HallDTO toDTO(HallEntity hallEntity);

    // map hall entity list to hall dto list
    List<HallDTO> toDTOList(List<HallEntity> hallEntities);

    // map hall dto to hall entity
    HallEntity toEntity(HallDTO hallDTO);
}
