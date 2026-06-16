package com.dating.example.service;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 示例 Service.
 * 
 * <p>实际业务 Service 应放在 service/impl/ 目录下。
 * Service 层负责业务编排和事务边界。
 */
@Service
public class ExampleService {

    /**
     * 根据 ID 获取示例数据.
     *
     * @param id 示例 ID
     * @return 包含 ID 和消息的 Map
     */
    public Map<String, Object> getExampleById(Long id) {
        return Map.of(
            "id", id,
            "message", "This is an example response from example-service"
        );
    }
}