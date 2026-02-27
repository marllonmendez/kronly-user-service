package com.marllonmendez.user.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.marllonmendez.user.enums.UserRole;
import com.marllonmendez.user.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
        UUID userId,
        String name,
        String email,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime createdAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime updatedAt,
        UserStatus userStatus,
        UserRole userRole
) {}