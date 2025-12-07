package com.isabelle.cinema.server.mapper.struct;

import com.isabelle.cinema.pojo.dto.ShowtimeSeatDTO;
import com.isabelle.cinema.pojo.entity.ShowtimeSeatEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ShowtimeSeatMapperStruct {
    // create an instance of the mapper
    ShowtimeSeatMapperStruct INSTANCE = Mappers.getMapper(ShowtimeSeatMapperStruct.class);

    // map showtime seat entity to showtime seat dto
    ShowtimeSeatDTO toDTO(ShowtimeSeatEntity showtimeSeatEntity);

    // map showtime seat entity list to showtime seat dto list
    List<ShowtimeSeatDTO> toDTOList(List<ShowtimeSeatEntity> showtimeSeatEntities);

    // map showtime seat dto to showtime seat entity
    ShowtimeSeatEntity toEntity(ShowtimeSeatDTO showtimeSeatDTO);
}
