package com.isabelle.cinema.server.service;

import com.github.fge.jsonpatch.JsonPatch;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.pojo.dto.ChangePasswordRequest;
import com.isabelle.cinema.pojo.dto.UserDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;

public interface UserService {
    PageInfo<UserResponseDTO> findAll(int page, int size);
    UserResponseDTO findOne(Long userId);
    UserResponseDTO create(UserDTO userDTO);
    UserResponseDTO update(Long userId, JsonPatch patch);
    void delete(Long userId);
    void changePassword(Long userId, ChangePasswordRequest request);
}
