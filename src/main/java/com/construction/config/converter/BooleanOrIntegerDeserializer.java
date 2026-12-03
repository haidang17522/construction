package com.construction.config.converter;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public class BooleanOrIntegerDeserializer extends StdDeserializer<Integer> {

    public BooleanOrIntegerDeserializer() {
        super(Integer.class);
    }

    @Override
    public Integer deserialize(JsonParser p, DeserializationContext ctxt) {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_TRUE) return 1;
        if (token == JsonToken.VALUE_FALSE) return 0;
        if (token == JsonToken.VALUE_NULL) return null;
        return p.getValueAsInt();
    }
}
