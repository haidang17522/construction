package com.construction.exception;


import com.construction.constant.ErrorCode;
import com.construction.constant.IErrorCode;

import java.io.Serial;

public class LoginFailedException extends BusinessException {
  /**
   *
   */
  @Serial
  private static final long serialVersionUID = -2413369480544216443L;
  private static final ErrorCode errorCode = ErrorCode.AUTH_LOGIN_FAILED;

  public LoginFailedException() {
    super(errorCode);
  }

  public LoginFailedException(IErrorCode errorCode) {
    super(errorCode);
  }

}
