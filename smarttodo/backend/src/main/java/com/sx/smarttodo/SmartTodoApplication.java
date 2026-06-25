package com.sx.smarttodo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.sx.smarttodo.mapper")
public class SmartTodoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartTodoApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  SmartTodo 智能待办事项管理系统 启动成功");
        System.out.println("  接口地址: http://localhost:8080");
        System.out.println("==============================================");
    }
}
