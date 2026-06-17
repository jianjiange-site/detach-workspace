package com.dating.post;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Post Service 启动类.
 * 
 * <p>UGC 内容服务，管理帖子、互动（点赞/评论）和 Feed 流。
 */
@SpringBootApplication
@EnableDiscoveryClient
public class PostApplication {

    public static void main(String[] args) {
        SpringApplication.run(PostApplication.class, args);
    }
}