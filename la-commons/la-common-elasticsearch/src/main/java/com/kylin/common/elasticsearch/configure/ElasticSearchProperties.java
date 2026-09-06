package com.kylin.common.elasticsearch.configure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * elasticsearch 配置
 * 4.0：前缀统一改成 la.*——这不是 spring-data-elasticsearch 官方的属性类，
 * 借用 spring.* 保留命名空间容易和官方以后新增的真实配置项冲突。
 *
 * @author wuhao
 * @version 1.0 - 2021-03-11
 */
@ConfigurationProperties("la.elasticsearch")
public class ElasticSearchProperties {

    private String host;
    private int port;

    private boolean isAuth;
    private String username;
    private String password;

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isAuth() {
        return isAuth;
    }

    public void setAuth(boolean auth) {
        isAuth = auth;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
