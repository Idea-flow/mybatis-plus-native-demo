package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.SmartFactoryBean;

/**
 * 这是 MyBatis-Plus Native Mapper 工厂 Bean，
 * 用于在 Spring AOT 与 Native 模式下按统一方式创建 Mapper 代理对象，避免为每个 Mapper 单独写 `@Bean` 方法。
 *
 * @param <T> Mapper 接口类型
 */
public class MybatisPlusNativeMapperFactoryBean<T> implements SmartFactoryBean<T>, BeanFactoryAware {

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
     * Spring BeanFactory。
     */
    private BeanFactory beanFactory;

    /**
     * 设置当前工厂负责创建的 Mapper 接口类型。
     *
     * @param mapperInterface Mapper 接口类型
     */
    public void setMapperInterface(Class<T> mapperInterface) {
        this.mapperInterface = mapperInterface;
    }

    /**
     * 注入 Spring BeanFactory，
     * 让 FactoryBean 在 AOT/Native 下也能按需延迟获取 `SqlSessionTemplate` 与 `SqlSessionFactory`。
     *
     * @param beanFactory Spring BeanFactory
     * @throws BeansException 注入异常
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    /**
     * 创建 Mapper 代理对象。
     *
     * @return Mapper 代理实例
     */
    @Override
    public T getObject() {
        SqlSessionFactory currentSqlSessionFactory = resolveSqlSessionFactory();
        SqlSessionTemplate currentSqlSessionTemplate = resolveSqlSessionTemplate();
        if (!currentSqlSessionFactory.getConfiguration().hasMapper(mapperInterface)) {
            currentSqlSessionFactory.getConfiguration().addMapper(mapperInterface);
        }
        return currentSqlSessionTemplate.getMapper(mapperInterface);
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

    /**
     * 声明当前 FactoryBean 不需要在容器启动早期被急切初始化，
     * 避免 Spring 在类型推断阶段过早拉起 MyBatis 与 DataSource 链路。
     *
     * @return 始终返回 false
     */
    @Override
    public boolean isEagerInit() {
        return false;
    }

    /**
     * 解析 `SqlSessionTemplate`。
     * 优先复用已缓存实例，其次从容器按需获取，避免依赖 AOT 生成的 setter 注入代码。
     *
     * @return SqlSessionTemplate 实例
     */
    private SqlSessionTemplate resolveSqlSessionTemplate() {
        if (sqlSessionTemplate == null) {
            if (beanFactory == null) {
                throw new IllegalStateException("SqlSessionTemplate 尚未初始化，且 BeanFactory 不可用");
            }
            sqlSessionTemplate = beanFactory.getBean(SqlSessionTemplate.class);
        }
        return sqlSessionTemplate;
    }

    /**
     * 解析 `SqlSessionFactory`。
     * 优先复用已缓存实例，其次从容器按需获取，确保 Native 运行时创建 Mapper 代理时依赖完整。
     *
     * @return SqlSessionFactory 实例
     */
    private SqlSessionFactory resolveSqlSessionFactory() {
        if (sqlSessionFactory == null) {
            if (beanFactory == null) {
                throw new IllegalStateException("SqlSessionFactory 尚未初始化，且 BeanFactory 不可用");
            }
            sqlSessionFactory = beanFactory.getBean(SqlSessionFactory.class);
        }
        return sqlSessionFactory;
    }
}
