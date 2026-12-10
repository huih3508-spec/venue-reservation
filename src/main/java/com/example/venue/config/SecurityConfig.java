package com.example.venue.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// "BCryptPasswordEncoder"："Spring Security"提供的密码加密工具，单向加密，适合存用户密码
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration  //标记这是一个配置类
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    // 注入过滤器
    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    // 密码加密Bean
    @Bean //方法上的注解，把这个方法返回的对象注册成 Spring 的"Bean"
    public BCryptPasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    // 安全过滤链，配置放行规则
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 不需要登录，直接放行
                        .requestMatchers(
                                "/user/register",
                                "/user/login",
                                "/venue/list",
                                "/venue/page",          // 新增：分页搜索
                                "/venue/detail/*",      // 新增：场馆详情
                                "/session/list/**",
                                "/comment/list/**",
                                // ↓ 接口文档（不对游客放行就会 401，访问 doc.html 是空白/401）
                                "/doc.html",
                                "/webjars/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-resources/**",
                                "/favicon.ico"
                        ).permitAll()
                        // 其余接口需要认证（交给JWT过滤器校验）
                        .anyRequest().authenticated()
                )
                // ↓ 新增：未登录 / 无权限时，也返回和 Result 一样的结构
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> writeJson(res, 401, "未登录或登录已过期"))
                        .accessDeniedHandler((req, res, ex) -> writeJson(res, 403, "无权限访问"))
                );
        // 单独一行添加过滤器，不容易链式报错
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();

    }
        private void writeJson(HttpServletResponse response, int code, String msg) throws IOException {
            response.setStatus(code);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"code\":" + code + ",\"msg\":\"" + msg + "\",\"data\":null}");
        }
}
//这个"SecurityConfig"是配置类，作用：把"BCryptPasswordEncoder（BCrypt 密码加密器）"交给 Spring容器，变成一个 Bean，
// 后面我们就可以用 "@Autowired" 注入拿来加密密码。
