package com.construction.utils;

import com.construction.config.converter.*;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
public class ConvertObjectUtils {
    private static final ObjectMapper OBJECT_MAPPER;

    static {
        OBJECT_MAPPER = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                // Jackson 3 default true -> giữ hành vi cũ: null cho field primitive = giá trị mặc định
                .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .build();
    }

    public static String toJson(Object o) {
        try {
            if (o == null) {
                return null;
            }
            return OBJECT_MAPPER.writeValueAsString(o);
        } catch (Exception e) {
            log.warn(">>> Error ObjectConvertUtils toJson()", e);
        }
        return null;
    }

    public static String tryToJson(Object o) {
        try {
            return OBJECT_MAPPER.writeValueAsString(o);
        } catch (Exception e) {
            log.warn(">>> Error ObjectConvertUtils tryToJson()", e);
        }
        return "";
    }

    public static <T> T toObject(String s, Class<T> clazz) {
        try {
            if (s == null) {
                return null;
            }
            return OBJECT_MAPPER.readValue(s, clazz);
        } catch (Exception e) {
            log.warn(">>> Error ObjectConvertUtils toObject()", e);
        }
        return null;
    }

    public static <D> D convertToDTO(Object object, Class<D> clazz) {
        if (object == null) {
            return null;
        }
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        modelMapper.addConverter(new TimestampToStringConverter());
        modelMapper.addConverter(new BigDecimalToStringConverter());
        modelMapper.addConverter(new StringToArrayStringConverter());
        return modelMapper.map(object, clazz);
    }

    public static <D> D convertToEntities(Object object, Class<D> clazz) {
        if (object == null) {
            return null;
        }
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        modelMapper.addConverter(new StringToTimestampConverter());
        modelMapper.addConverter(new StringToBigDecimalConverter());
        modelMapper.addConverter(new ArrayStringToStringConverter());
        return modelMapper.map(object, clazz);
    }

    public static <T> T getArrayFromJson(String s, String field, Class<T> clazz) {
        try {
            if (s == null || field == null) {
                return null;
            }
            JsonNode jsonNode = OBJECT_MAPPER.readTree(s);
            return OBJECT_MAPPER.convertValue(jsonNode.get(field), clazz);
        } catch (Exception e) {
            log.warn(">>> Error ObjectConvertUtils getArrayFromJson()", e);
        }
        return null;
    }
}
