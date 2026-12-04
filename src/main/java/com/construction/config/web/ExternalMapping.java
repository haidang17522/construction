package com.construction.config.web;

import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RequestMapping
public @interface ExternalMapping {

    /**
     * Tương đương value của @RequestMapping trước đây
     */
    @AliasFor(annotation = RequestMapping.class, attribute = "value")
    String value() default "";
}
