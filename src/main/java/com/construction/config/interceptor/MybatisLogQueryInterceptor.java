package com.construction.config.interceptor;

import com.construction.service.log.AsyncLogService;
import com.construction.utils.AppUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Service;

@Slf4j
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class})
})
@Service("mybatisLogInterceptor")
@RequiredArgsConstructor
public class MybatisLogQueryInterceptor implements Interceptor {
    private final AsyncLogService asyncLogService;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        String trace = AppUtils.generateRandomString(5);
        asyncLogService.logSql(invocation, trace);

        long begin = System.currentTimeMillis();
        Object result = invocation.proceed();
        long end = System.currentTimeMillis();
        log.info("[{}]>>>Execute SQL Time Consuming: {}s<<<", trace, (double) (end - begin) / 1000);
        return result;
    }

}
