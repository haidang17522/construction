package com.construction.dto.request;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.PatternField;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelationshipUpdateItem {
    @NotBlankField(fieldName = "id")
    private Long id;

    @NotBlankField(fieldName = "relationStatus")
    @PatternField(regex = "ACTV|DLTD", fieldName = "relationStatus")
    private String relationStatus;
}
