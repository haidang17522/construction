package com.construction.dto.common;

import com.construction.utils.PagingUtils;
import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.util.List;

@Data
public class PageResponse<T, U> {
    private List<T> list;
    private PageInfo<U> pageInfo;

    public MetaData getMetaData() {
        return PagingUtils.getPageResponse(pageInfo);
    }
}
