package com.example.venue;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication; //SpringApplication  Spring Boot启动入口类  作用："run"方法启动容器
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication  //SpringBootApplication  启动类组合注解  作用：标记这是Spring Boot应用
@MapperScan("com.example.venue.mapper") //作用: 告诉 MyBatis：去 "com.example.venue.mapper" 包下扫描所有接口，把它们注册成 Mapper Bean，注入到 Service 里使用
public class VenueReservationApplication {
    public static void main(String[] args) {  //main方法：程序入口
        SpringApplication.run(VenueReservationApplication.class, args);
    }
}

//这是整个工程的入口类: 运行 'main' 方法启动 Spring Boot 应用，同时负责扫描组件、注册 Mapper。
//为什么要扫描 Mapper?
//因为 Mapper 是接口，本身没有实现类，MyBatis 需要在启动时为它们生成代理对象，否则 Service 注入 Mapper 会报找不到 Bean。