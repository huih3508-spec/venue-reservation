package com.example.venue.config;

import com.example.venue.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Component  //标记这是一个"Spring"组件，启动时扫描注册; 过滤器要被"Spring"管理，才能注入"JwtUtil"、被加入过滤链
public class JwtFilter extends OncePerRequestFilter {  //OncePerRequestFilter: Spring 提供的过滤器基类
    @Autowired
    private JwtUtil jwtUtil;  //容器里注入之前写好的 JwtUtil，用来校验和解析 token。
    public static ThreadLocal<Long> userIdThreadLocal = new ThreadLocal<>(); //public static 公开静态，类名直接访问，"不用实例化"; ThreadLocal<Long> 线程局部变量，存 Long 类型（userId）

    @Override //重写父类 OncePerRequestFilter 的方法 //protected 受保护，供框架调用 //void: 无返回值  //HTTP 请求对象，读请求头、参数 //HTTP 响应对象 //过滤器链，用来放行
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException { //声明可能抛出的两类异常
        String token = request.getHeader("Authorization");
        if(token != null && jwtUtil.valid(token)) {
            Long uid = jwtUtil.getUserId(token);
            userIdThreadLocal.set(uid); //存进ThreadLocal //注意：当前过滤器只是"存身份"，并没有直接拦截返回401；是否拦截、哪些接口必须登录，由"Controlle" 里判断"uid==null"决定

            // 新增这一段：给 Spring Security 装上认证信息
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(uid, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        try{
            filterChain.doFilter(request,response);//放行请求  -把"请求和响应"传给过滤器链的下一环，最终到达Controller; -这一行不能漏：漏了请求会中断，接口 404/无响应; -"Controller处理完业务后，代码才继续往下走"
        }finally {  //用finally 无论成功还是异常，必定清理
            userIdThreadLocal.remove(); //清理动作执行时机: 写在"filterChain.doFilter(...)"之后：Controller 已经处理完毕，再清理。即使业务抛异常，这个清理动作一般也应保证执行（更严谨可放 finally）。

            // 顺带清空上下文，规范一点
            SecurityContextHolder.clearContext();
        }
        }
}
//登录校验过滤器
//这是一个"过滤器（Filter）"，不是拦截器！每次 "浏览器/前端" 发请求过来，先经过它。
//它做的事：从请求头拿到token → 校验token是否合法 → 如果合法，解析出'userId'，放到'ThreadLocal'里，后面 Controller/Service 随时可以拿当前登录用户id；
//请求走完之后清除'ThreadLocal'，防止内存泄漏。
