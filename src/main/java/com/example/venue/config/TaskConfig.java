package com.example.venue.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration //配置类注解  作用：标记这是Spring配置类
@EnableScheduling  //开启定时任务注解  作用：激活 "@Scheduled" 调度
public class TaskConfig {
}
//TaskConfig.java（定时任务配置）
//这个配置类不需要写方法，只靠两个注解完成开启调度的目的。属于 "标记型配置"