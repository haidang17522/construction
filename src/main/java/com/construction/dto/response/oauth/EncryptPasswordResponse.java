package com.construction.dto.response.oauth;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EncryptPasswordResponse {
    private String passwordEncrypt;
}
