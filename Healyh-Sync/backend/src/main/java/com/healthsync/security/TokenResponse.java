package com.healthsync.security;

public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserDto user) {
}
