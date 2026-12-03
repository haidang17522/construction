package com.construction.validation.validator;

import com.construction.validation.annotation.Masking;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class MaskingSerializer extends ValueSerializer<Object> {

    private final int prefix;
    private final int suffix;
    private final char maskChar;

    public MaskingSerializer() {
        this.prefix = 2;
        this.suffix = 2;
        this.maskChar = '*';
    }

    public MaskingSerializer(int prefix, int suffix, char maskChar) {
        this.prefix = Math.max(prefix, 0);
        this.suffix = Math.max(suffix, 0);
        this.maskChar = maskChar;
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt)
            throws JacksonException {

        if (value == null) {
            gen.writeNull();
            return;
        }

        String rawValue = String.valueOf(value);
        gen.writeString(mask(rawValue, prefix, suffix, maskChar));
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext ctxt, BeanProperty property) {

        if (property == null) {
            return this;
        }

        Masking masking = property.getAnnotation(Masking.class);

        if (masking == null) {
            masking = property.getContextAnnotation(Masking.class);
        }

        if (masking == null) {
            return this;
        }

        return new MaskingSerializer(
                masking.prefix(),
                masking.suffix(),
                masking.maskChar()
        );
    }

    private String mask(String value, int prefix, int suffix, char maskChar) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        int length = value.length();

        if (length <= prefix + suffix) {
            return String.valueOf(maskChar).repeat(length);
        }

        String start = value.substring(0, prefix);
        String end = value.substring(length - suffix);
        int maskLength = length - prefix - suffix;

        return start + String.valueOf(maskChar).repeat(maskLength) + end;
    }

}
