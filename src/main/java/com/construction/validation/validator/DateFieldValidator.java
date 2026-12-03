package com.construction.validation.validator;

import com.construction.constant.AppConstants;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.DateField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@Component
@RequiredArgsConstructor
public class DateFieldValidator implements ConstraintValidator<DateField, String> {

    private String message;
    private String fieldName;
    private String[] args;

    @Override
    public void initialize(DateField annotation) {
        this.message = annotation.message();
        this.fieldName = annotation.fieldName();
        this.args = annotation.args();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }

        String pattern = AppConstants.getDateFormat();

        try {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern(pattern.replace("yyyy", "uuuu"))
                    .withResolverStyle(ResolverStyle.STRICT);

            formatter.parse(value);

            return true;
        } catch (Exception e) {
            String messageTemplateWithParams =
                    ValidationUtils.getMessageTemplateWithParams(this.message, this.fieldName, this.args);

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
                    .addConstraintViolation();

            return false;
        }
    }
}
