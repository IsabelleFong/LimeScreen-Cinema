package com.isabelle.cinema.server.mapper.struct;

import com.isabelle.cinema.pojo.dto.BookingDTO;
import com.isabelle.cinema.pojo.dto.BookingResponseDTO;
import com.isabelle.cinema.pojo.entity.BookingEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapperStruct {
    // create an instance of the mapper
//    BookingMapperStruct INSTANCE = Mappers.getMapper(BookingMapperStruct.class);

    // map booking entity to booking dto
    BookingDTO toDTO(BookingEntity bookingEntity);

    // map booking entity list to booking dto list
    List<BookingDTO> toDTOList(List<BookingEntity> bookingEntities);

    // map booking dto to booking entity
    BookingEntity toEntity(BookingDTO bookingDTO);
}
