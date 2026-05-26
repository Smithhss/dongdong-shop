package com.cjc.config;

import com.cjc.realm.LoginRealm;
import org.apache.shiro.authc.credential.HashedCredentialsMatcher;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.filter.authc.LogoutFilter;
import org.apache.shiro.web.filter.mgt.DefaultFilter;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.LinkedHashMap;


/**
 * shiro的配置类
 */
@Configuration
public class ShiroConfig {


    @Bean
    public HashedCredentialsMatcher hashedCredentialsMatcher(){
        HashedCredentialsMatcher hash = new HashedCredentialsMatcher();
        //指定加密方式
        hash.setHashAlgorithmName("md5");
        //指定加密次数
        hash.setHashIterations(7);
        //指定编码（是否存储为16进制）
        hash.setStoredCredentialsHexEncoded(true);

        return hash;
    }

    @Bean
    public LoginRealm loginRealm(){
        LoginRealm loginRealm = new LoginRealm();
        loginRealm.setCredentialsMatcher(hashedCredentialsMatcher());
        return loginRealm;
    }

    @Bean
    public DefaultWebSecurityManager securityManager(){
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(loginRealm());
        return securityManager;
    }

    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(){

        ShiroFilterFactoryBean factoryBean = new ShiroFilterFactoryBean();
        factoryBean.setSecurityManager(securityManager());

        // 一定要有序。
        LinkedHashMap<String, String> map = new LinkedHashMap<>();

        map.put("/sso/operatorLogin", DefaultFilter.anon.name()); // 放行资源
        map.put("/sso/sellerLogin", DefaultFilter.anon.name()); // 放行资源
        map.put("/**",DefaultFilter.authc.name()); // 拦截所有

        factoryBean.setFilterChainDefinitionMap( map);

        return factoryBean;
    }
}
