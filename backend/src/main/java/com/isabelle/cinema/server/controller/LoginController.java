package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.LoginRequestDTO;
import com.isabelle.cinema.pojo.dto.LoginResponseDTO;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.security.JwtUtil;
import com.isabelle.cinema.server.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @PostMapping
    public ResponseEntity<Result<?>> login(@RequestBody LoginRequestDTO loginRequestDTO) {
        try {
            // authenticate user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDTO.getUsername(),
                            loginRequestDTO.getPassword()));

            // get user role
            UserEntity userEntity = userMapper.selectByUsername(loginRequestDTO.getUsername());
            String role = userEntity.getRole();

            // get user id
            Long userId = userEntity.getId();

            // generate token
            String jwt = jwtUtil.generateToken(loginRequestDTO.getUsername(), role);
            LoginResponseDTO loginResponseDTO = new LoginResponseDTO(userId, jwt, role);

            return ResponseEntity.ok(Result.success("200", loginResponseDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Result.error("401",
                    "Invalid Credentials"));
        }
    }

}
