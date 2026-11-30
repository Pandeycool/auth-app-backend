package com.substring.auth.auth_app_backend.dtos;

import jakarta.persistence.Column;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor

public class RoleDto {

    private UUID id;


    private String name;
}
