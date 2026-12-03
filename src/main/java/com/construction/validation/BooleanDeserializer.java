package com.construction.validation;

import com.construction.constant.ErrorCode;
import com.construction.exception.FieldValidationException;
import com.construction.validation.annotation.BooleanField;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

@Slf4j
public class BooleanDeserializer extends ValueDeserializer<Boolean> {

    private String messageKey = "";


    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
        if (property != null) {
            BooleanField annotation = property.getAnnotation(BooleanField.class);
            if (annotation != null) {
                this.messageKey = annotation.fieldName();
            }
        }
        return this;
    }

    @Override
    public Boolean getNullValue(DeserializationContext ctxt) {
        log.error(">> BooleanDeserializer.getNullValue() field is null, messageKey: {}", messageKey);
        throw new FieldValidationException(ErrorCode.CMN_PARAM_INVALID, messageKey);
    }

    @Override
    public Boolean deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        JsonToken token = p.currentToken();

        if (token == JsonToken.VALUE_TRUE) {
            return Boolean.TRUE;
        }
        if (token == JsonToken.VALUE_FALSE) {
            return Boolean.FALSE;
        }
        log.error(">> deserialize.deserialize() invalid boolean value: {}", p.getText());
        throw new FieldValidationException(ErrorCode.CMN_PARAM_INVALID, messageKey);
    }

}
