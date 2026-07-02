package com.userservice.artis_backend.authentication.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String realm;
    private String email;
    private String password;
}
