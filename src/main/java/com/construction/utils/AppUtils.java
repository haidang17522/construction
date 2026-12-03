package com.construction.utils;

import com.construction.constant.AppConstants;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Map;

public class AppUtils {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom random = new SecureRandom();

    private AppUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static String generateRandomString(int length) {
        try {
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                int index = random.nextInt(CHARACTERS.length());
                sb.append(CHARACTERS.charAt(index));
            }
            return sb.toString();
        } catch (Exception e) {
            return "TRACE";
        }
    }

    public static String resolveDbType(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            return AppConstants.DB_TYPE_BY_PRODUCT_NAME.entrySet().stream()
                    .filter(entry -> entry.getKey().equalsIgnoreCase(productName))
                    .map(Map.Entry::getValue)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "No supported database type found for product: " + productName
                    ));
        }
    }

    public static Resource[] resolveResources(
            PathMatchingResourcePatternResolver resolver,
            String locationPattern
    ) {
        try {
            return resolver.getResources(locationPattern);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to resolve resources: " + locationPattern,
                    ex
            );
        }
    }

    public static Resource[] loadMapperResources(String dbType, String... mapperGroups) {
        String basePath = "classpath*:mapper";
        PathMatchingResourcePatternResolver resolver =
                new PathMatchingResourcePatternResolver();

        return Arrays.stream(mapperGroups)
                .map(group -> "%s/%s_%s/*.xml".formatted(basePath, group, dbType))
                .map(pattern -> resolveResources(resolver, pattern))
                .flatMap(Arrays::stream)
                .toArray(Resource[]::new);
    }
}
