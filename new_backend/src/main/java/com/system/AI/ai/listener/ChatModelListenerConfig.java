package com.system.AI.ai.listener;

import com.system.AI.ai.AiCodeHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatModelListenerConfig {
    private static final Logger log = LoggerFactory.getLogger(AiCodeHelper.class);

    // 0.29.1 版本没有内置的 ChatModelListener，需要自定义监听逻辑
    // 可以通过 AOP 或直接在服务层添加日志

    public void logRequest(String request) {
        log.info("AI Request: {}", request);
    }

    public void logResponse(String response) {
        log.info("AI Response: {}", response);
    }

    public void logError(String error) {
        log.error("AI Error: {}", error);
    }
}