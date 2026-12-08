package com.echoofmemories.project;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Echo of Memories Project - 主启动类
 * 
 * @author Echo of Memories
 * @version 1.0.0
 * @since 2025
 */
@SpringBootApplication
@MapperScan("com.echoofmemories.project.mapper")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("Echo of Memories Project Backend Started Successfully!");
    }

}