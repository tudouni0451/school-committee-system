package com.example;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication // 组合注解 @Configuration 配置类
                       //         @EnableAutoConfiguration 自动配置
                       //         @ComponentScan 扫描当前包及其子包的组件

@MapperScan("com.example.mapper") // 告诉MyBatis在com.example.mapper包下找所有的Mapper接口
@EnableScheduling
public class SpringbootApplication { //整个系统的入口
    public static void main(String[] args) {
        SpringApplication.run(SpringbootApplication.class, args);
    }
}
