package com.construction.dto.request.auth;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EncryptPasswordRequest {
    @NotBlank
    private String password;
    @NotBlank
    private String publicKey;
}
