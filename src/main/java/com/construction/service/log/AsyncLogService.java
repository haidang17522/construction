package com.construction.service.log;

import org.apache.ibatis.plugin.Invocation;

public interface AsyncLogService {
    void logSql(Invocation invocation, String trace);
}
