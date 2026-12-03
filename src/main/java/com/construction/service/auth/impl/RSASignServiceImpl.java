package com.construction.service.auth.impl;

import com.construction.config.properties.SignatureKeyProperties;
import com.construction.constant.MgmtErrorCode;
import com.construction.exception.BusinessException;
import com.construction.service.auth.RSASignService;
import com.construction.utils.SignatureUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RSASignServiceImpl implements RSASignService {
    private final SignatureKeyProperties signatureKeyProperties;

    @Override
    public String sign(Object data) {
        try {
            return SignatureUtils.sign(data, signatureKeyProperties.getPrivateKey());
        } catch (Exception e) {
            log.error(">>> RSASignServiceImpl.sign() : {}", e.getMessage(), e);
            throw new BusinessException(MgmtErrorCode.CREATE_SIGNATURE_FAILED);
        }
    }

    @Override
    public boolean verify(Object data, String signature) {
        try {
            return SignatureUtils.verify(data, signature, signatureKeyProperties.getPublicKey());
        } catch (Exception e) {
            log.error(">>> RSASignServiceImpl.verify() : {}", e.getMessage(), e);
            throw new BusinessException(MgmtErrorCode.VERIFY_SIGNATURE_FAILED);
        }
    }
}
