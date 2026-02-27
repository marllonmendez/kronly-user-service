package com.marllonmendez.user.mappers;

import com.marllonmendez.user.dtos.UserRequestDTO;
import com.marllonmendez.user.dtos.UserResponseDTO;
import com.marllonmendez.user.entities.UserEntity;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface UserMapper {

    UserEntity toEntity(UserRequestDTO userRequestDTO);
    UserResponseDTO toDTO(UserEntity userEntity);

}
