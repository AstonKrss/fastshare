package com.fastshare;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * FastShare 主启动类
 * 核心注解说明：
 * - @SpringBootApplication: Spring Boot核心注解，标识为Spring Boot应用
 * - @MapperScan: MyBatis Mapper接口扫描路径
 * - @EnableAsync: 开启异步方法支持
 * - @EnableScheduling: 开启定时任务支持
 */
@SpringBootApplication
@MapperScan("com.fastshare.mapper")
@EnableAsync
@EnableScheduling
public class FastShareApplication {
    public static void main(String[] args) {
        SpringApplication.run(FastShareApplication.class, args);
    }
}
