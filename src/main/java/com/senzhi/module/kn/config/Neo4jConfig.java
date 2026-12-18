package com.senzhi.module.kn.config;

import java.util.concurrent.TimeUnit;

import org.neo4j.driver.AuthToken;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Config;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.util.StringUtils;

/**
 * 知识图谱图数据库连接：本地课设环境用无认证的 Neo4j Community，只连本机 bolt 端口。
 * 模块：kn（M2）　日期：2026-12-18
 */
@Configuration
@PropertySource("classpath:neo4j.properties")
public class Neo4jConfig {

    @Value("${neo4j.uri:bolt://localhost:7687}")
    private String uri;

    @Value("${neo4j.username:}")
    private String username;

    @Value("${neo4j.password:}")
    private String password;

    /** 驱动全应用共用一个，连接池由驱动内部维护，容器关闭时自动释放。 */
    @Bean(destroyMethod = "close")
    public Driver neo4jDriver() {
        Config config = Config.builder().withConnectionTimeout(5L, TimeUnit.SECONDS).build();
        AuthToken token = StringUtils.hasText(username)
                ? AuthTokens.basic(username, password) : AuthTokens.none();
        return GraphDatabase.driver(uri, token, config);
    }
}