package com.construction.dto.request;

import com.construction.validation.annotation.NotBlankField;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelationshipUpdateRoleItem {
    @NotBlankField(fieldName = "id")
    private String id;
    @NotBlankField(fieldName = "status")
    private String status;
}
