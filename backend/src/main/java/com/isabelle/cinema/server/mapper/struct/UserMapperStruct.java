package com.isabelle.cinema.server.mapper.struct;

import com.isabelle.cinema.pojo.dto.UserDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;
import com.isabelle.cinema.pojo.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapperStruct {

    // create an instance of the mapper
    UserMapperStruct INSTANCE = Mappers.getMapper(UserMapperStruct.class);

    // map user entity to user dto
    UserResponseDTO toDTO(UserEntity userEntity);

    // map user entity list to user dto list
    List<UserResponseDTO> toDTOList(List<UserEntity> users);

    // map user dto to user entity
    UserEntity toEntity(UserDTO userDTO);
}
