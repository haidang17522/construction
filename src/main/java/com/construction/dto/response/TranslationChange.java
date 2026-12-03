package com.construction.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationChange {
    private Long id;
    private String action;
    private String entityType;
    private String refKey;
    private String fieldName;
    private String locale;
    private String before;
    private String after;
    private String value;

    public static TranslationChange from(TranslationChange change, String valueJson) {
        return TranslationChange.builder()
                .id(change.getId())
                .entityType(change.getEntityType())
                .refKey(change.getRefKey())
                .fieldName(change.getFieldName())
                .locale(change.getLocale())
                .value(valueJson)
                .build();
    }
}
