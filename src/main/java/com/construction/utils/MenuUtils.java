package com.construction.utils;

import com.construction.dto.response.MenuResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MenuUtils {
    private MenuUtils() {
    }

    public static List<MenuResponse> getMenuResponses(List<MenuResponse> menuItems) {
        GenericTreeBuilder<MenuResponse> builder = new GenericTreeBuilder<>();
        return builder.buildSortedTree(
                menuItems,
                MenuResponse::getModuleId,
                MenuResponse::getParentId,
                ArrayList::new,
                MenuResponse::setSubModuleList,
                (parent, child) -> parent.getSubModuleList().add(child),
                MenuResponse::getSubModuleList,
                Comparator.comparing(MenuResponse::getSortOrder)
        );
    }
}
