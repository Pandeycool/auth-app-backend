package com.substring.auth.auth_app_backend.controllers;

import com.substring.auth.auth_app_backend.config.payload.LoginRequest;
import com.substring.auth.auth_app_backend.config.payload.TokenResponse;
import com.substring.auth.auth_app_backend.dtos.UserDto;
import com.substring.auth.auth_app_backend.entities.User;
import com.substring.auth.auth_app_backend.repositories.UserRepository;
import com.substring.auth.auth_app_backend.services.AuthService;
import com.substring.auth.auth_app_backend.services.Impl.JwtService;
import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")

public class AuthController {

private  final AuthService authService;
private final UserRepository  userRepository;
private final JwtService jwtService;
private final ModelMapper modelMapper;
private final AuthenticationManager authenticationManager;
    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody UserDto userDto)
    {
         UserDto registered= authService.registerUser(userDto);
         return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest loginRequest)
    {
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),loginRequest.getPassword()));

    User user= userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(()->new BadCredentialsException("Invalid Email or password"));
    String accessToken= jwtService.generateAccessToken(user);
    String refreshToken= jwtService.generateRefreshToken(user, UUID.randomUUID().toString());

    return ResponseEntity.ok(new TokenResponse(accessToken,refreshToken,modelMapper.map(user, UserDto.class)));
    }


}
