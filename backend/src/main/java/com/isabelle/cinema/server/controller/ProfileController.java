package com.isabelle.cinema.server.controller;

import com.github.fge.jsonpatch.JsonPatch;
import com.isabelle.cinema.common.exception.UserNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.ChangePasswordRequest;
import com.isabelle.cinema.pojo.dto.UserDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.server.service.UserService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<Result<UserResponseDTO>> getMyProfile(@PathVariable Long userId) {
        try {
            UserResponseDTO userDTO = userService.findOne(userId);
            return ResponseEntity.ok(Result.success("200", userDTO));
        } catch(UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch(RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<Result<UserResponseDTO>> updateMyProfile(@PathVariable Long userId, @RequestBody JsonPatch patch) {
        try {
            UserResponseDTO updatedUserDTO = userService.update(userId, patch);
            return ResponseEntity.ok(Result.success("200", updatedUserDTO));
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/change-password/{userId}")
    public ResponseEntity<Result<?>> changePassword(@PathVariable Long userId, @RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(userId, request);
            return ResponseEntity.ok(Result.success(("200"), "Password updated successfully"));
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Result<UserDTO>> deleteMyAccount(@PathVariable Long userId) {
        try {
            userService.delete(userId);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}
