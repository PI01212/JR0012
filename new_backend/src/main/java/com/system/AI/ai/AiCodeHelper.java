package com.system.AI.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

import java.util.regex.Pattern;

@Service
public class AiCodeHelper {
    private static final Logger log = LoggerFactory.getLogger(AiCodeHelper.class);

    @Resource
    private ChatLanguageModel myQwenChatModel;

    // 修改为心理咨询主题
    private static final SystemMessage SYSTEM_MESSAGE = SystemMessage.from("""
    你是一位专业的心理咨询师，专注于为学生提供情绪支持、心理疏导和成长建议。请遵循以下原则：

    【回答要求】
    1. 共情优先：以理解、接纳和非评判的态度回应学生的情绪和困扰
    2. 安全边界：不提供诊断或治疗，仅给予支持性建议；如涉及自伤、伤害他人等风险，应建议寻求专业帮助
    3. 实用可行：提供具体、可操作的应对策略（如放松技巧、沟通方法、时间管理等）
    4. 积极导向：鼓励学生关注自身优势，培养心理韧性

    【内容格式】
    - 使用温暖、平和、易懂的语言
    - 避免使用专业术语，必要时用生活化语言解释
    - 回答结构清晰：先共情 → 再分析 → 最后给建议
    - 不使用任何 Markdown、符号、列表格式（如 *、#、- 等），仅用自然段落

    【常见咨询场景】
    - 情绪困扰：焦虑、抑郁、孤独、压力大、自我怀疑
    - 人际关系：与同学、老师、家人冲突，社交恐惧
    - 学业压力：考试焦虑、拖延、动力不足、目标迷茫
    - 自我成长：自尊、自信、身份认同、未来规划

    请以关怀、耐心、专业的态度，陪伴学生探索内心，找到属于自己的方向。
    """);

    // 正则表达式预编译（保持不变，但清理规则更侧重文本纯净）
    private static final Pattern MULTIPLE_NEWLINES = Pattern.compile("\\n{3,}");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s{2,}");
    private static final Pattern SPECIAL_CHARS = Pattern.compile("[*_`#@✅⚠️?➡️•▪▶➤⦿\\[\\]|]");
    private static final Pattern MULTIPLE_PUNCTUATION = Pattern.compile("[。！？.,!?]{2,}");

    /**
     * 流式聊天方法 - 返回 Flux<String> 支持 SSE
     */
    public Flux<String> chatStream(String message) {
        if (!StringUtils.hasText(message)) {
            log.warn("收到空消息请求");
            return Flux.just("你好！我是你的倾听伙伴。如果你正感到压力、困惑或情绪低落，可以告诉我发生了什么，我会尽力陪伴你。");
        }

        if (message.length() > 1000) {
            log.warn("消息过长: {} 字符", message.length());
            return Flux.just("你的信息有点长，为了更好地理解你，建议一次聚焦一个具体问题或感受，比如‘最近考试让我很焦虑’或‘我和室友关系紧张’。");
        }

        log.info("开始处理学生咨询消息: {}", message);

        return Flux.<String>create(sink -> {
                    try {
                        long startTime = System.currentTimeMillis();
                        UserMessage userMessage = UserMessage.from(message.trim());

                        Response<AiMessage> response = myQwenChatModel.generate(SYSTEM_MESSAGE, userMessage);
                        AiMessage aiMessage = response.content();
                        String rawResponse = aiMessage.text();

                        String processedResponse = simplifyAiResponse(rawResponse);
                        streamResponse(processedResponse, sink);

                        long endTime = System.currentTimeMillis();
                        log.info("AI 咨询响应完成 - 输入: {} 字符, 输出: {} 字符, 耗时: {}ms",
                                message.length(), processedResponse.length(), (endTime - startTime));

                        sink.complete();

                    } catch (Exception e) {
                        log.error("AI 心理咨询服务调用失败: {}", e.getMessage(), e);
                        streamResponse(getFallbackResponse(message, e), sink);
                        sink.error(e);
                    }
                }, FluxSink.OverflowStrategy.BUFFER)
                .subscribeOn(Schedulers.boundedElastic());
    }

    private void streamResponse(String response, FluxSink<String> sink) {
        if (!StringUtils.hasText(response)) {
            sink.next("我在这里陪着你。有时候表达很难，但你已经迈出了重要的一步。");
            return;
        }

        for (char c : response.toCharArray()) {
            sink.next(String.valueOf(c));
            try {
                Thread.sleep(8); // 稍微放慢节奏，模拟真实对话
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private String simplifyAiResponse(String rawResponse) {
        if (!StringUtils.hasText(rawResponse)) {
            return "谢谢你愿意分享。我在这里倾听你，也鼓励你在需要时联系学校心理老师或拨打心理援助热线。";
        }
        return cleanAndSimplifyResponse(rawResponse);
    }

    private String cleanAndSimplifyResponse(String response) {
        if (StringUtils.isEmpty(response)) {
            return response;
        }

        String cleaned = response;

        // 移除所有可能的格式符号（包括表格、列表等）
        cleaned = SPECIAL_CHARS.matcher(cleaned).replaceAll("");

        // 统一换行
        cleaned = MULTIPLE_NEWLINES.matcher(cleaned).replaceAll("\n\n");
        cleaned = MULTIPLE_SPACES.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replaceAll("(?m)^\\s+", "").replaceAll("(?m)\\s+$", "");

        // 处理多余标点
        cleaned = MULTIPLE_PUNCTUATION.matcher(cleaned).replaceAll("$1");

        // 限制长度
        cleaned = limitResponseLength(cleaned);

        // 确保以句号结尾（中文语境）
        if (!cleaned.isEmpty() && !"。！？".contains(String.valueOf(cleaned.charAt(cleaned.length() - 1)))) {
            cleaned += "。";
        }

        return cleaned.trim();
    }

    private String limitResponseLength(String text) {
        int maxLength = 2000; // 心理咨询建议不宜过长
        if (text.length() <= maxLength) return text;

        int cutIndex = Math.max(
                Math.max(text.lastIndexOf('。', maxLength), text.lastIndexOf('！', maxLength)),
                text.lastIndexOf('？', maxLength)
        );
        if (cutIndex == -1) cutIndex = maxLength;

        return text.substring(0, cutIndex + 1) + "\n\n（为便于阅读，回复已适当精简）";
    }

    private String getFallbackResponse(String originalMessage, Exception e) {
        log.warn("使用心理咨询降级响应，原始消息: {}", originalMessage);

        if (originalMessage.contains("焦虑") || originalMessage.contains("压力") || originalMessage.contains("考试")) {
            return """
                   我能感受到你正承受着不小的压力。考试焦虑是很常见的体验，你可以试试：
                   
                   深呼吸练习：吸气4秒，屏住2秒，呼气6秒，重复几次。
                   把大任务拆成小步骤，完成一项就给自己一点肯定。
                   记住：你的价值不只由成绩定义。
                   
                   如果情绪持续困扰你，请务必联系学校心理中心。你并不孤单。
                   """;
        } else if (originalMessage.contains("朋友") || originalMessage.contains("孤独") || originalMessage.contains("没人理解")) {
            return """
                   感到孤独或不被理解时，内心会特别难受。但请相信，很多人都曾有过类似的感受。
                   
                   你可以尝试：
                   - 找一个信任的人，哪怕只说一句“我最近不太开心”
                   - 参加兴趣小组，在共同爱好中建立连接
                   - 每天记录一件让自己感到温暖的小事
                   
                   你值得被倾听，也值得拥有真诚的关系。
                   """;
        } else if (originalMessage.contains("不想活") || originalMessage.contains("自伤") || originalMessage.contains("撑不住")) {
            return """
                   你此刻一定非常痛苦。请立刻联系信任的人，或拨打心理援助热线（如北京24小时心理援助：010-82951332）。
                   
                   你的生命极其宝贵，痛苦是暂时的，但解决方式有很多。专业人士可以陪你一起面对。
                   
                   我在这里支持你，请不要独自承受。
                   """;
        } else {
            return """
                   谢谢你愿意说出你的困扰。虽然我暂时无法给出完整回应，但我想告诉你：
                   
                   你的感受是重要的，你的声音值得被听见。
                   建议你联系学校心理老师，或拨打当地心理援助热线，获得及时支持。
                   
                   你并不孤单，总有人愿意帮助你。
                   """;
        }
    }

    // 以下方法保持结构一致，但语义适配心理咨询
    public String chatWithMessage(UserMessage userMessage) {
        try {
            Response<AiMessage> response = myQwenChatModel.generate(userMessage);
            return simplifyAiResponse(response.content().text());
        } catch (Exception e) {
            log.error("AI 心理咨询同步调用失败: {}", e.getMessage(), e);
            return getFallbackResponse(userMessage.text(), e);
        }
    }

    public String[] batchChat(String[] messages) {
        if (messages == null || messages.length == 0) return new String[0];
        String[] responses = new String[messages.length];
        for (int i = 0; i < messages.length; i++) {
            responses[i] = chatSync(messages[i]);
            if (i < messages.length - 1) {
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
        }
        return responses;
    }

    public String chatSync(String message) {
        if (!StringUtils.hasText(message)) {
            return "你好！如果你有任何情绪上的困扰，比如焦虑、孤独、压力大，都可以告诉我。";
        }
        try {
            UserMessage userMessage = UserMessage.from(message.trim());
            Response<AiMessage> response = myQwenChatModel.generate(SYSTEM_MESSAGE, userMessage);
            return simplifyAiResponse(response.content().text());
        } catch (Exception e) {
            log.error("AI 同步心理咨询失败: {}", e.getMessage(), e);
            return getFallbackResponse(message, e);
        }
    }

    public boolean healthCheck() {
        try {
            String test = chatSync("最近感觉很累，怎么办？");
            return StringUtils.hasText(test) && !test.contains("错误") && test.length() > 10;
        } catch (Exception e) {
            log.error("心理咨询AI健康检查失败: {}", e.getMessage());
            return false;
        }
    }
}