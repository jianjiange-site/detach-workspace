package com.dating.example.controller;

import com.dating.example.service.ExampleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 示例 Controller.
 * 
 * <p>仅用于验证服务正常启动，不含实际业务逻辑。
 * 业务 Controller 应放在对应业务域包下。
 */
@RestController
@RequestMapping("/api/example")
@RequiredArgsConstructor
public class ExampleController {

    private final ExampleService exampleService;

    /**
     * 健康检查接口.
     *
     * @return 包含服务名称和状态的消息
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "service", "example-service",
            "status", "UP",
            "message", "Service is running"
        );
    }

    /**
     * 根据 ID 获取示例数据.
     *
     * @param id 示例 ID
     * @return 示例数据
     */
    @GetMapping("/{id}")
    public Map<String, Object> getExample(@PathVariable Long id) {
        return exampleService.getExampleById(id);
    }
}