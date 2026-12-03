package com.construction.dao.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Error Response")
public class ErrorDefinition {
    private String errorCode;
    private String exampleResponse;
    private String language;
    private String errorMessage;
    private Date createdDate;
    private Date lastUpdated;
}
