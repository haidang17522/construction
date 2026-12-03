package com.construction.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationValueEntry {
    private Long id;
    private String entityType;
    private String refKey;
    private String fieldName;
    private String locale;
    private String value;

    public static TranslationValueEntry from(TranslationChange change, String valueJson) {
        return TranslationValueEntry.builder()
                .id(change.getId())
                .entityType(change.getEntityType())
                .refKey(change.getRefKey())
                .fieldName(change.getFieldName())
                .locale(change.getLocale())
                .value(valueJson)
                .build();
    }
}
