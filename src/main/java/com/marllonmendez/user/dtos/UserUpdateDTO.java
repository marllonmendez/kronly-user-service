package com.marllonmendez.user.dtos;

import jakarta.validation.constraints.Email;

public record UserUpdateDTO(
   String name,
   @Email String email,
   String password
) {}
