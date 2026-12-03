package com.construction.config;

import com.construction.config.interceptor.MybatisLogQueryInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.boot.autoconfigure.MybatisProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;


@Configuration(proxyBeanMethods = false)
@MapperScan(
        basePackages = "com.construction.dao.mapper",
        sqlSessionTemplateRef = "cmsSqlSessionTemplate"
)
@RequiredArgsConstructor
@Slf4j
public class CmsMybatisConfig {
    private final MybatisProperties mybatisProperties;

    @Bean("cmsSqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(
            @Qualifier("cmsDataSource") DataSource dataSource,
            @Qualifier("mybatisLogInterceptor") MybatisLogQueryInterceptor logInterceptor
    ) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver()
            .getResources("classpath*:mapper/**/*.xml"));
        factoryBean.setConfigurationProperties(mybatisProperties.getConfigurationProperties());
        return getSqlSessionFactory(
                logInterceptor,
                factoryBean
        );
    }


    public SqlSessionFactory getSqlSessionFactory(MybatisLogQueryInterceptor mybatisInterceptor,
                                                  SqlSessionFactoryBean sqlSessionFactoryBean) throws Exception {
        sqlSessionFactoryBean.setPlugins(mybatisInterceptor);
        log.info(">>> MyBatis plugins registered: {}",
                mybatisInterceptor.getClass().getSimpleName());

        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setJdbcTypeForNull(JdbcType.NULL);
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.getTypeHandlerRegistry().register(BooleanToIntegerHandler.class);
        sqlSessionFactoryBean.setConfiguration(configuration);
        return sqlSessionFactoryBean.getObject();
    }

    @Primary
    @Bean("cmsSqlSessionTemplate")
    public SqlSessionTemplate sqlSessionTemplate(@Qualifier("cmsSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory, ExecutorType.SIMPLE);
    }

}
