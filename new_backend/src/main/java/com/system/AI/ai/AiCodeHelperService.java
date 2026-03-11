package com.system.AI.ai;

import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AiCodeHelperService {

    String chat(String userMessage);

    Report chatForReport(String userMessage);

    record Report(String name, List<String> suggestionList) {
    }

    // 0.29.1 版本的流式对话方法
    Flux<String> chatStream(@dev.langchain4j.service.MemoryId int memoryId,
                            @UserMessage String userMessage);
}