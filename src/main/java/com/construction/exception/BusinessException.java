package com.construction.exception;

import com.construction.constant.IErrorCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import java.util.List;

@Getter
@Setter
public class BusinessException extends BaseAppException {
  private IErrorCode errorCode;
  private List<?> errors;

  public BusinessException(String statusCode, String messageKey, String target,
      String... messageArgs) {
    super(messageKey, target, statusCode, HttpStatus.BAD_REQUEST, true, messageArgs);
  }

  public BusinessException(IErrorCode errorCode) {
    super(errorCode.getMessage(), null, errorCode.getCode(), errorCode.getHttpStatus(), true, StringUtils.EMPTY);
    this.errorCode = errorCode;
  }

  public  BusinessException(IErrorCode errorCode, String... messageArgs) {
    super(errorCode.getMessage(), null, errorCode.getCode(), errorCode.getHttpStatus(), true, messageArgs);
    this.errorCode = errorCode;
  }

  public BusinessException(IErrorCode errorCode, List<?> errors) {
    super(errorCode.getMessage(), null, errorCode.getCode(), errorCode.getHttpStatus(), true, StringUtils.EMPTY);
    this.errorCode = errorCode;
    this.errors    = errors;
  }
}
