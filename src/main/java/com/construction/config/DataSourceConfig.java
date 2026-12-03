package com.construction.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.ibatis.mapping.VendorDatabaseIdProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Config transaction manager for multiple DataSource
 * JpaTransactionManager -> sử dụng chung quản lý cho cả JPA và MyBatis
 */

@Slf4j
@Configuration(value = "cmsDataSourceConfig", proxyBeanMethods = false)
@ConfigurationProperties("spring.datasource")
@EnableTransactionManagement(order = Ordered.LOWEST_PRECEDENCE - 1)
public class DataSourceConfig extends HikariConfig {

    @Bean("cmsDataSource")
    public DataSource dataSource() {
        HikariDataSource hikariDataSource = new HikariDataSource(this);
        log.info(">>> CmsDataSourceConfig jdbcUrl: {}", hikariDataSource.getJdbcUrl());
        log.info(">>> CmsDataSourceConfig username: {}", hikariDataSource.getUsername());
        log.info(">>> CmsDataSourceConfig schema: {}", hikariDataSource.getSchema());
        log.info(">>> CmsDataSourceConfig connection pool: minIdle={}, maxPoolSize={}, idleTimeout={}, connectionTimeout={}",
                hikariDataSource.getHikariConfigMXBean().getMinimumIdle(),
                hikariDataSource.getHikariConfigMXBean().getMaximumPoolSize(),
                hikariDataSource.getHikariConfigMXBean().getIdleTimeout(),
                hikariDataSource.getHikariConfigMXBean().getConnectionTimeout());
        return hikariDataSource;
    }


    @Bean("cmsTransactionManager")
    public PlatformTransactionManager cmsDataSourceTransactionManager(@Qualifier("cmsDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

}
