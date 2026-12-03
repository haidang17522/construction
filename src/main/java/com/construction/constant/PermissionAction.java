package com.construction.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PermissionAction {
    VIEW("VIEW"),
    UPDATE("UPDATE"),
    DELETE("DELETE"),
    SUBMIT("SUBMIT"),
    APPROVE("APPROVE"),
    PILOT("PILOT"),
    GO_LIVE("GOLIVE"),
    VIEW_PG("VIEW_PG"),
    CREATE("CREATE"),
    QUERY("QUERY"),
    ALL("ALL");

    private final String code;
}
