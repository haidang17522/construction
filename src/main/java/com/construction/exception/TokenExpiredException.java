package com.construction.exception;
import com.construction.constant.ApiStatusCodeConstant;
import org.springframework.http.HttpStatus;

public class TokenExpiredException extends BaseAppException {
  /**
   *
   */
  private static final long serialVersionUID = -2413369480544216443L;
  private static final String MESSAGE_KEY = "auth.token.exprired";
  private static final String TARGET = "Token is expired";
  private static final String STATUS_CODE = ApiStatusCodeConstant.UNAUTHORIZED;

  public TokenExpiredException() {
    super(MESSAGE_KEY, TARGET, STATUS_CODE, HttpStatus.UNAUTHORIZED, true);
  }

}
