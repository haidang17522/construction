package com.construction.exception;


import com.construction.constant.IErrorCode;
import com.construction.utils.LanguageUtils;
import com.construction.utils.MessageUtils;
import lombok.Getter;

import java.io.Serial;

@Getter
public class FieldValidationException extends BaseAppException {
  @Serial
  private static final long serialVersionUID = 1L;
  private final String originalMessageKey;
  private final String formattedMessage;

  public FieldValidationException(IErrorCode errorCode, String messageKey) {
    super(buildValidationMessage(errorCode.getCode(), messageKey), errorCode.getCode(),
        errorCode.getCode(), errorCode.getHttpStatus(), false);
    this.originalMessageKey = messageKey;
    this.formattedMessage = buildValidationMessage(errorCode.getCode(), messageKey);
  }

  private static String buildValidationMessage(String fieldNameKey, String messageKey) {
    String language = LanguageUtils.getLanguage();
    String template = MessageUtils.getMessageFromDB(fieldNameKey, language);
    String fieldNameFromI18N = MessageUtils.getMessage(messageKey, language);

      return template.replace("{0}", fieldNameFromI18N);
  }

}

