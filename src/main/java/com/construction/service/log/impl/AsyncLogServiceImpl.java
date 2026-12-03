package com.construction.service.log.impl;

import com.construction.service.log.AsyncLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Invocation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class AsyncLogServiceImpl implements AsyncLogService {
    private final Pattern pattern = Pattern.compile("param\\d+");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Value("${app.enable-log-sql:true}")
    private String enableLogSql;

    @Override
    @Async("libTaskExecutor")
    public void logSql(Invocation invocation, String trace) {
        try {
            MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
            Object parameter = invocation.getArgs()[1];
            BoundSql boundSql = mappedStatement.getBoundSql(parameter);

            String sql = StringUtils.defaultIfEmpty(boundSql.getSql(), "NULL").replaceAll("\\s+", " ").trim();
            Object parameterObject = boundSql.getParameterObject();
            Object paramLog;
            if (parameterObject instanceof Map clonedParameterMap) {
                clonedParameterMap.keySet().removeIf(key -> pattern.matcher((String) key).matches());
                for (Object key : clonedParameterMap.entrySet()) {
                    if (clonedParameterMap.get(key) instanceof Date date) {
                        clonedParameterMap.put(key, dateFormat.format(date));
                    }
                }
                paramLog = clonedParameterMap;
            } else {
                paramLog = parameterObject;
            }
            if("true".equalsIgnoreCase(enableLogSql)) {
                log.info("[{}]=======SQL\t: {} ======= Parameter\t: {}", trace, sql, paramLog);
            }
        } catch (Throwable e) {
            log.warn("[{}]>>> MybatisInterceptor error: {} <<<", trace, e.getMessage());
        }
    }

}
