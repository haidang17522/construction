package com.construction.config.web;

import com.construction.constant.AppConstants;
import com.construction.constant.TraceHeader;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;
import java.util.Optional;

@Configuration
public class MessageConfig implements LocaleResolver {
    private static final String DEFAULT_LANGUAGE = AppConstants.VI_LOCALE;

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setCacheSeconds(3600);
        return messageSource;
    }

    @Bean
    public LocaleResolver localeResolver() {
        return new MessageConfig();
    }

    @Override
    @NonNull
    public Locale resolveLocale(HttpServletRequest request) {
        String lang = Optional.ofNullable(request.getHeader(TraceHeader.X_LANGUAGE)).orElse(DEFAULT_LANGUAGE);
        return Locale.forLanguageTag(lang.replace("_", "-"));
    }

    @Override
    public void setLocale(@NonNull HttpServletRequest request,
                          @Nullable HttpServletResponse response,
                          @Nullable Locale locale) {
    }

}
