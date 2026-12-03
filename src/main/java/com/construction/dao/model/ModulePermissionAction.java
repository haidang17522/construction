package com.construction.dao.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModulePermissionAction {
    private Long moduleId;
    private String actionCode;
    private String name;
    private String nameEn;
    private String isChecked;
}
