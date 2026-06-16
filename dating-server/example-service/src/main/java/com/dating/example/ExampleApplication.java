package com.dating.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Example Service 启动类.
 * 
 * <p>这是新服务的复制模板，包含标准目录结构和基础配置。
 * 复制此服务创建新服务时，请：
 * <ol>
 *   <li>复制整个目录并重命名</li>
 *   <li>修改 pom.xml 的 artifactId 和 name</li>
 *   <li>修改此启动类的包名</li>
 *   <li>修改 application-dev.yml 的 spring.application.name</li>
 * </ol>
 *
 * @author dating-team
 */
@SpringBootApplication
public class ExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleApplication.class, args);
    }
}