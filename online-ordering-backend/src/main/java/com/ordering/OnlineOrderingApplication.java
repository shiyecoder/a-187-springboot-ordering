package com.ordering;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 网上订餐系统启动类
 * 基于Spring Boot框架，自动扫描com.ordering包下的所有组件
 * 启动后提供RESTful API服务，默认端口通过application.yml配置
 */
@SpringBootApplication
public class OnlineOrderingApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(OnlineOrderingApplication.class, args);
    }
}
