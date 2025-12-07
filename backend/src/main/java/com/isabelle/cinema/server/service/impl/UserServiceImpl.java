package com.isabelle.cinema.server.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.UserDuplicateException;
import com.isabelle.cinema.common.exception.UserNotFoundException;
import com.isabelle.cinema.pojo.dto.BookingResponseDTO;
import com.isabelle.cinema.pojo.dto.ChangePasswordRequest;
import com.isabelle.cinema.pojo.dto.UserDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;
import com.isabelle.cinema.pojo.entity.BookingEntity;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.server.mapper.UserMapper;
import com.isabelle.cinema.server.mapper.struct.UserMapperStruct;
import com.isabelle.cinema.server.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserMapperStruct userMapperStruct;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public PageInfo<UserResponseDTO> findAll(int page, int size) {
        PageHelper.startPage(page, size);
        // check if user entities exists in the database
        try {
            // get all the user entities from the database using mapper
            List<UserEntity> userEntities = userMapper.selectAll();
            if (userEntities.isEmpty()) {
                throw new UserNotFoundException("No users found in the database");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<UserEntity> pageInfo = new PageInfo<>(userEntities);

                // convert to user dto list
                List<UserResponseDTO> userDTOList = userMapperStruct.toDTOList(userEntities);

                // Build a new PageInfo<UserResponseDTO> with the same metadata
                PageInfo<UserResponseDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(userDTOList);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve users from database");
        }
    }

    @Override
    public UserResponseDTO findOne(Long userId) {
        // check if user entity with given user id exists in the database
        try {
            // get the user with the given user id from the database using mapper
            UserEntity userEntity = userMapper.selectOne(userId);
            if (userEntity == null) {
                throw new UserNotFoundException("User with user id : " + userId + " does not exists");
            } else {
                // return user dto
                return userMapperStruct.toDTO(userEntity);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve user with user id : " + userId + " from database");
        }
    }

    @Override
    public UserResponseDTO create(UserDTO userDTO) {
        try {
            System.out.println("DTO Email: " + userDTO.getEmail());

            // convert the user dto to user entity
            UserEntity userEntity = userMapperStruct.toEntity(userDTO);

            // check whether email exists
            int duplicateEmail = userMapper.checkEmailExists(userDTO.getEmail());
            if (duplicateEmail > 0) {
                throw new UserDuplicateException("The email has been used");
            }

            // check whether username exists
            int duplicateUsername = userMapper.checkUsernameExists(userDTO.getUsername());
            if (duplicateUsername > 0) {
                throw new UserDuplicateException("The username already exists");
            } else {
                // set createDate
                userEntity.setCreateDate(LocalDate.now());

                // insert the user entity into the database using mapper
                userMapper.insert(userEntity);
                // convert and return user dto
                return userMapperStruct.toDTO(userEntity);
            }

        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to insert user in database " + e.getMessage());
        }
    }

    @Override
    public UserResponseDTO update(Long userId, JsonPatch patch){
        try {
            // retrieve user entity with the given user id
            UserEntity userEntity = userMapper.selectOne(userId);
            // check if user with given user id exists in the database
            if (userEntity == null) {
                throw new UserNotFoundException("User with user id : " + userId + " does not exists");
            }
            // convert user entity to json node
            JsonNode userNode = objectMapper.valueToTree(userEntity);
            // apply patch to user node
            JsonNode patchedUserNode = patch.apply(userNode);
            // convert user node to user entity
            UserEntity patchedUserEntity = objectMapper.treeToValue(patchedUserNode, UserEntity.class);
            // set modified date
            patchedUserEntity.setModifyDate(LocalDate.now());
            // update user in database
            userMapper.update(patchedUserEntity);
            // convert and return user entity to user dto
            return userMapperStruct.toDTO(patchedUserEntity);
        } catch (JsonPatchException e) {
            throw new RuntimeException("Failed to apply patch to json node");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert user node to user entity");
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update user in database");
        }
    }

    @Override
    public void delete(Long userId) {
        try {
            // get user entity with given user id
            UserEntity userEntity = userMapper.selectOne(userId);
            if (userEntity == null) {
                throw new UserNotFoundException("User with user id : " + userId + " does not exists");
            } else {
                // delete user from database
                userMapper.delete(userId);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to delete user from database");
        }
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        try {
            // get user entity with given user id
            UserEntity userEntity = userMapper.selectOne(userId);
            if (userEntity == null) {
                throw new UserNotFoundException("User with user id : " + userId + " does not exists");
            } else {
                // check if old password exists
                String oldPassword = userMapper.getPassword(userId);
                if (oldPassword.matches(request.getOldPassword())) {
                    // update the password
                    userMapper.updatePassword(userId, request.getNewPassword());
                } else {
                    throw new RuntimeException("Old Password is incorrect");
                }
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to change password in database");
        }
    }
}
