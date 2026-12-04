package com.construction.config.web;

import com.construction.constant.AppConstants;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configures path matching options for the application.
     * In this implementation, a global prefix is added to all REST controllers.
     *
     * @param configurer The {@link PathMatchConfigurer} to customize.
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", c ->
                c.isAnnotationPresent(RestController.class) && !c.isAnnotationPresent(ExternalMapping.class)
        );
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new CaseInsensitiveEnumConverterFactory());
    }

    @Bean
    public Converter<String, LocalDate> localDateConverter() {
        return source -> LocalDate.parse(source, strictDateFormatter(AppConstants.getDateFormat()));
    }

    private DateTimeFormatter strictDateFormatter(String pattern) {
        return new DateTimeFormatterBuilder()
                .parseStrict()
                .appendPattern(pattern.replace("yyyy", "uuuu"))
                .toFormatter()
                .withResolverStyle(ResolverStyle.STRICT);
    }

    private static final class CaseInsensitiveEnumConverterFactory implements ConverterFactory<String, Enum<?>> {
        @Override
        public <T extends Enum<?>> @NonNull Converter<String, T> getConverter(@NonNull Class<T> targetType) {
            return source -> {
                if (source.isBlank()) {
                    return null;
                }
                String trimmed = source.trim();
                for (T constant : targetType.getEnumConstants()) {
                    if (constant.name().equalsIgnoreCase(trimmed)) {
                        return constant;
                    }
                }
                throw new IllegalArgumentException(
                        "No enum constant " + targetType.getCanonicalName() + "." + trimmed);
            };
        }
    }
}
