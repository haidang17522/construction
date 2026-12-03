package com.construction.exception;

import com.construction.constant.ApiStatusCodeConstant;
import org.springframework.http.HttpStatus;

public class UnauthorizedClientException extends BaseAppException {

  private static final long serialVersionUID = -2413369480544216443L;
  private static final String MESSAGE_KEY = "auth.app.unauthorized";
  private static final String TARGET = "client id or secret";
  private static final String STATUS_CODE = ApiStatusCodeConstant.UNAUTHORIZED;

  public UnauthorizedClientException() {
    super(MESSAGE_KEY, TARGET, STATUS_CODE, HttpStatus.UNAUTHORIZED, true);
  }
}
