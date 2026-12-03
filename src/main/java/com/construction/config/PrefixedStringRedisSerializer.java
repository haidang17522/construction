package com.construction.config;

import org.springframework.data.redis.serializer.RedisSerializer;

import java.nio.charset.StandardCharsets;

public class PrefixedStringRedisSerializer implements RedisSerializer<String> {

    private final String prefix;

    public PrefixedStringRedisSerializer(String prefix) {
        this.prefix = prefix.endsWith(":") ? prefix : prefix + ":";
    }

    @Override
    public byte[] serialize(String key) {
        if (key == null) return new byte[0];
        return (prefix + key).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String deserialize(byte[] bytes) {
        if (bytes == null) return null;
        String key = new String(bytes, StandardCharsets.UTF_8);
        return key.startsWith(prefix) ? key.substring(prefix.length()) : key;
    }
}
