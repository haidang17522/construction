package com.construction.utils;

import com.construction.constant.status.BaseStatus;
import com.construction.dto.request.RelationshipUpdateItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class RelationshipUpdateUtils {
    private RelationshipUpdateUtils() {
        /* This utility class should not be instantiated */
    }

    public static Set<Long> getActiveIds(List<RelationshipUpdateItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptySet();
        }

        return items.stream().filter(item -> BaseStatus.ACTV.equals(item.getRelationStatus()))
                .map(RelationshipUpdateItem::getId).collect(Collectors.toSet());
    }

    public static Set<Long> getDeletedIds(List<RelationshipUpdateItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptySet();
        }

        return items.stream().filter(item -> BaseStatus.DLTD.equals(item.getRelationStatus()))
                .map(RelationshipUpdateItem::getId).collect(Collectors.toSet());
    }
}
