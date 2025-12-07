package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.common.exception.UserDuplicateException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.UserDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;
import com.isabelle.cinema.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/register")
@CrossOrigin(origins = "http://localhost:5173")
public class RegisterController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<Result<UserResponseDTO>> registerUser(@RequestBody UserDTO userDTO) {
        try {
            UserResponseDTO createdUserDTO = userService.create(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdUserDTO));
        } catch (UserDuplicateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.error("400", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}
