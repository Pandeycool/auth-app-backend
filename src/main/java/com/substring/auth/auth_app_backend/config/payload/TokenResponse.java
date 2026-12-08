package com.substring.auth.auth_app_backend.config.payload;

import com.substring.auth.auth_app_backend.dtos.UserDto;

public record TokenResponse(String accessToken, String refreshToken, UserDto userDto) {


}

