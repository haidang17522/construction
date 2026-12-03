package com.construction.utils;

import com.construction.constant.ErrorCode;
import com.construction.dto.common.MetaData;
import com.construction.exception.BusinessException;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class PagingUtils {
    private PagingUtils() {
        /* This utility class should not be instantiated */
    }

    public static <T> MetaData getPageResponse(PageInfo<T> page) {
        if (Objects.isNull(page)) {
            return null;
        }
        return MetaData.builder()
                .pageSize(page.getPageSize())
                .pageNo(page.getPageNum())
                .totalPages(page.getPages())
                .totalItems(page.getTotal())
                .isNext(page.isHasNextPage())
                .isPrev(page.isHasPreviousPage())
                .build();
    }

    private static final Set<String> VALID_DIRECTIONS = Set.of("asc", "desc");

    public static String buildOrderBy(String sort, String defaultOrderBy, Map<String, String> sortFieldMap) {
        if (StringUtils.isBlank(sort)) {
            return defaultOrderBy;
        }

        String[] parts = sort.split(",");
        if (parts.length != 2) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        String field = parts[0].trim();
        String direction = parts[1].trim().toLowerCase(Locale.ROOT);

        if (!VALID_DIRECTIONS.contains(direction)) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        String column = sortFieldMap.get(field);
        if (column == null) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        return column + " " + direction;
    }
}
