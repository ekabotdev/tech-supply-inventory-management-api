package com.ekabotdev.techsupply.user.dto;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role
) {
}