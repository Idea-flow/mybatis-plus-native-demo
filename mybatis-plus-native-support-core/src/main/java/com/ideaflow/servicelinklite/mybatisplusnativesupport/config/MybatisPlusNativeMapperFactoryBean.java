package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 这是 MyBatis-Plus Native Mapper 工厂 Bean，
 * 用于在 Spring AOT 与 Native 模式下按统一方式创建 Mapper 代理对象，避免为每个 Mapper 单独写 `@Bean` 方法。
 *
 * @param <T> Mapper 接口类型
 */
public class MybatisPlusNativeMapperFactoryBean<T> implements FactoryBean<T> {

    /**
     * 当前工厂负责创建的 Mapper 接口类型。
     */
    private Class<T> mapperInterface;

    /**
     * MyBatis 的 SqlSessionTemplate。
     */
    private SqlSessionTemplate sqlSessionTemplate;

    /**
     * MyBatis 的 SqlSessionFactory。
     */
    private SqlSessionFactory sqlSessionFactory;

    /**
     * 设置当前工厂负责创建的 Mapper 接口类型。
     *
     * @param mapperInterface Mapper 接口类型
     */
    public void setMapperInterface(Class<T> mapperInterface) {
        this.mapperInterface = mapperInterface;
    }

    /**
     * 注入 SqlSessionTemplate。
     *
     * @param sqlSessionTemplate MyBatis SqlSessionTemplate
     */
    @Autowired
    public void setSqlSessionTemplate(SqlSessionTemplate sqlSessionTemplate) {
        this.sqlSessionTemplate = sqlSessionTemplate;
    }

    /**
     * 注入 SqlSessionFactory。
     *
     * @param sqlSessionFactory MyBatis SqlSessionFactory
     */
    @Autowired
    public void setSqlSessionFactory(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 创建 Mapper 代理对象。
     *
     * @return Mapper 代理实例
     */
    @Override
    public T getObject() {
        if (!sqlSessionFactory.getConfiguration().hasMapper(mapperInterface)) {
            sqlSessionFactory.getConfiguration().addMapper(mapperInterface);
        }
        return sqlSessionTemplate.getMapper(mapperInterface);
    }

    /**
     * 返回当前 FactoryBean 生产的对象类型。
     *
     * @return Mapper 接口类型
     */
    @Override
    public Class<?> getObjectType() {
        return mapperInterface;
    }

    /**
     * 声明当前工厂创建的是单例 Mapper 代理。
     *
     * @return 始终返回 true
     */
    @Override
    public boolean isSingleton() {
        return true;
    }
}
