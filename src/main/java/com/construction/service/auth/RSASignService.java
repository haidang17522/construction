package com.construction.service.auth;

public interface RSASignService {
    String sign(Object data);

    boolean verify(Object data, String signature);
}
