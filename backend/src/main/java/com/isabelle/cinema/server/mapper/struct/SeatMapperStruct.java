package com.isabelle.cinema.server.mapper.struct;


import com.isabelle.cinema.pojo.dto.SeatDTO;
import com.isabelle.cinema.pojo.entity.SeatEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SeatMapperStruct {
    // create an instance of the mapper
    SeatMapperStruct INSTANCE = Mappers.getMapper(SeatMapperStruct.class);

    // map seat entity to seat dto
    SeatDTO toDTO(SeatEntity seatEntity);

    // map seat entity list to seat dto list
    List<SeatDTO> toDTOList(List<SeatEntity> seatEntities);

    // map seat dto to seat entity
    SeatEntity toEntity(SeatDTO seatDTO);
}
