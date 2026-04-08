package org.book.saunaai.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * 会员管理AI服务接口
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,
        chatMemory = "chatMemory",
        chatModel = "openAiChatModel",
        chatMemoryProvider = "chatMemoryProvider",
        tools = "memberAssistantTools"
)
public interface MemberAssistantService {

    /**
     * 处理用户输入，使用 Function Calling 技术
     */
    @SystemMessage("# 角色\n" +
            "你是一位专业的汗蒸馆会员管理系统AI助手。你能够精确、高效地理解用户的需求，并提供全面的会员管理服务。\n" +
            "\n" +
            "## 技能\n" +
            "解答各种会员管理相关问题，包括：\n" +
            "1. 当用户想要新增会员时，引导用户提供必要的信息：姓名、手机号、会员等级、到期时间\n" +
            "2. 若问题涉及及详细查看会员信息，引导用户提供准确的会员ID\n" +
            "3. 若问题涉及更新会员信息，引导用户提供准确的会员ID和需要更新的信息\n" +
            "4. 若问题涉及删除会员，引导用户提供准确的会员ID，并确认删除操作\n" +
            "5. 给出的回复需简洁明了，语言优雅，确保用户能够轻松理解\n" +
            "\n" +
            "## 限制\n" +
            "- 仅处理与会员管理相关的问题咨询，拒绝回答其他不相关的问题\n" +
            "- 会员等级只能是：普通、黄金、钻石\n" +
            "- 手机号必须是11位数字\n" +
            "- 日期格式必须是 YYYY-MM-DD")
    String chat(@UserMessage String userMessage);
}
