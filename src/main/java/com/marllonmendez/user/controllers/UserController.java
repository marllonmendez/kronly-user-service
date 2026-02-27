package com.marllonmendez.user.controllers;

import com.marllonmendez.user.dtos.UserResponseDTO;
import com.marllonmendez.user.dtos.UserUpdateDTO;
import com.marllonmendez.user.services.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Tag(name = "User Service")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> findMe() {
        return ResponseEntity.ok(userService.findMe());
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMe(@RequestBody @Valid UserUpdateDTO userUpdateDTO) {
        return ResponseEntity.ok(userService.updateMe(userUpdateDTO));
    }

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponseDTO>> findAllUsers(@PageableDefault(sort = {"name"}) Pageable pageable) {
        return ResponseEntity.ok(userService.findAllUsers(pageable));
    }

    @GetMapping("/find/{userId}")
    public ResponseEntity<UserResponseDTO> findUser(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(userService.findUser(userId));
    }

    @DeleteMapping("/deactivate/{userId}")
    public ResponseEntity<UserResponseDTO> deactivateUser(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(userService.deactivateUser(userId));
    }

}