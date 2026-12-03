package com.construction.dto.request.user;

import com.construction.dto.request.PageSearchRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Search criteria for users.
 */
@Getter
@Setter
@Schema(description = "User search request")
public class UserSearchRequest extends PageSearchRequest {
    @Schema(description = "Keyword for searching by code, name, username, email, or phone")
    private String keyword;

    @Schema(description = "Status")
    private String status;

    @Schema(description = "List of organization IDs for filtering")
    private List<Long> orgIds;
}
