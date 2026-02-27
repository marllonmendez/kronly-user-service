package com.marllonmendez.user.enums;

import lombok.Getter;

@Getter
public enum UserRole {

    ADMIN("admin"),
    DEFAULT("default");

    private final String role;

    UserRole(String role) {
        this.role = role;
    }

}
