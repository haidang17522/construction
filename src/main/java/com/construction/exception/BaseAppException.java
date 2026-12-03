package com.construction.exception;

import com.construction.dto.common.ErrorResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
@Getter
public abstract class BaseAppException extends RuntimeException {

  /**
   *
   */
  private static final long serialVersionUID = -7129791238733339024L;
  private final String messageKey;
  // key để lấy message trong messages.properties, message trả ra cho người dùng
  private final String target;       // field gây lỗi
  private final HttpStatus httpStatus; // mã HTTP trả về cho API
  private final String statusCode; // mã HTTP trả về cho API
  private final String[] messageArgs;

  protected BaseAppException(String messageKey, String target, String statusCode,
      HttpStatus httpStatus) {
    this(messageKey, target, statusCode, httpStatus, true);
  }

  protected BaseAppException(String messageKey,
                             String target,
                             String statusCode,
                             HttpStatus httpStatus,
                             boolean logToFile,
                             String... messageArgs) {
    super(messageKey);
    this.messageKey = messageKey;
    this.target = target;
    this.httpStatus = httpStatus;
    this.statusCode = statusCode;
    this.messageArgs = messageArgs;
  }

    /**
   * Format message với MessageFormat
   *
   * @param messagePattern pattern từ messages.properties
   * @return formatted message
   */
  public String getFormattedMessage(String messagePattern) {
      return ErrorResponse.getFormattedMessage(messagePattern, messageArgs);
  }
}
