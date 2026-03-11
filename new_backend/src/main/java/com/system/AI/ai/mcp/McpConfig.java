package com.system.AI.ai.mcp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {

    @Value("${bigmodel.api-key}")
    private String apiKey;

    // 0.29.1 版本不支持 MCP，需要移除或使用其他方式
    // 可以使用普通的 HTTP 客户端实现类似功能

    /*
    @Bean
    public RestTemplate mcpRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add("Authorization", apiKey);
            return execution.execute(request, body);
        });
        return restTemplate;
    }
    */
}