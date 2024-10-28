package com.comp5348.group06.onlinestore.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .csrf(csrf -> csrf.disable());

            /*// 配置请求授权
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login").permitAll() // 允许未认证用户访问登录页面
                .requestMatchers("/customers/**").authenticated() // 其他请求需要认证
                .anyRequest().authenticated() // 其他请求需要认证
        )
                // 配置表单登录
                .formLogin(form -> form
                        .loginPage("/login") // 自定义登录页面
                        .permitAll() // 允许所有用户访问登录页面
                )
                // 配置注销
                .logout(logout -> logout
                        .permitAll() // 允许所有用户访问注销
                );*/

        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
