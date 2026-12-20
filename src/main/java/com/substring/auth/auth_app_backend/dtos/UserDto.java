package com.substring.auth.auth_app_backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.substring.auth.auth_app_backend.entities.Provider;
import com.substring.auth.auth_app_backend.entities.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UserDto {


    private UUID id;

    private String email;

    private String  name;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String image;
    @Builder.Default
    private Boolean enable=true;
    private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();

    private Provider provider=Provider.LOCAL;


    private Set<RoleDto> roles=new HashSet<>();






}
