package com.substring.auth.auth_app_backend.payload;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Setter
@Getter
public class LoginRequest {
    String email;
    String password;
}
