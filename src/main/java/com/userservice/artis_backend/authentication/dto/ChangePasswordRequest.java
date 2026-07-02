package com.userservice.artis_backend.authentication.dto;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String realm;
    private String email;
    private String newPassword;
    private String accessToken; // token actuel pour vérifier
}