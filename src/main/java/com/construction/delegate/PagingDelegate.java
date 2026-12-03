package com.construction.delegate;

import com.construction.constant.AppConstants;
import com.construction.constant.SystemParamKeys;
import com.construction.service.systemparam.SystemParamService;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PagingDelegate {

    private final SystemParamService systemParamService;

    public int getPageSizeDynamic(Integer pageSizeRequest) {
        String pageSizeStr = systemParamService.getValueByKey(SystemParamKeys.KEY_MAX_PAGE_SIZE);
        int pageSizeSystem = NumberUtils.toInt(pageSizeStr, AppConstants.DEFAULT_PAGE_SIZE);
        // Ưu tiên lấy theo Clients nhưng không vượt quá setting tham số hệ thống
        if (pageSizeRequest != null && pageSizeRequest > 0 && pageSizeRequest <= pageSizeSystem) {
            return pageSizeRequest;
        }
        return pageSizeSystem;
    }

    public void startPage(int pageNum, int pageSize) {
        int pageSizeSystem = getPageSizeDynamic(pageSize);
        PageMethod.startPage(pageNum, pageSizeSystem);
    }

    public void startPage(int pageNum, int pageSize, String orderBy) {
        int pageSizeSystem = getPageSizeDynamic(pageSize);
        PageMethod.startPage(pageNum, pageSizeSystem, orderBy);
    }

}
