package com.construction.service.rsa;


import com.construction.exception.BusinessException;

public interface RSAService {
    String getPublicKeyBase64();

    String getPublicKeyString();

    String decrypt(String encryptedText) throws BusinessException;

    String encrypt(String plainText) throws BusinessException;

    String encrypt(String plainText, String publicKey) throws BusinessException;


}
