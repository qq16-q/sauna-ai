package org.book.saunaai.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.book.saunaai.dao.pojo.Member;
import org.book.saunaai.utils.DeepSeekLLMUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.format.DateTimeParseException;

@Service
public class MemberAiToolService {
    private static final Logger logger = LoggerFactory.getLogger(MemberAiToolService.class);

    @Autowired
    private MemberService memberService;

    @Autowired
    private DeepSeekLLMUtil deepSeekLLMUtil;

    private final Gson gson = new Gson();

    // 手机号正则表达式
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /**
     * 处理用户输入，使用 Function Calling 技术
     */
    public String handleUserInput(String userInput, List<DeepSeekLLMUtil.Message> conversationHistory) {
        try {
            // 添加系统提示
            List<DeepSeekLLMUtil.Message> messages = new ArrayList<>();
            messages.add(new DeepSeekLLMUtil.Message("system",
                    "你是汗蒸馆会员管理系统的AI助手。你可以帮助用户进行会员管理操作，包括新增、查询、更新和删除会员信息。" +
                            "当用户想要进行会员操作时，请友好地引导用户提供必要的信息。" +
                            "会员等级只能是：普通、黄金、钻石。" +
                            "手机号必须是11位数字。" +
                            "日期格式必须是 YYYY-MM-DD。"));

            // 添加历史对话
            if (conversationHistory != null && !conversationHistory.isEmpty()) {
                messages.addAll(conversationHistory);
            }

            // 添加用户当前输入
            messages.add(new DeepSeekLLMUtil.Message("user", userInput));

            // 创建工具列表
            List<DeepSeekLLMUtil.Tool> tools = DeepSeekLLMUtil.createMemberTools();

            // 调用 DeepSeek API
            DeepSeekLLMUtil.ChatResponse response = deepSeekLLMUtil.chatWithFunctionCalling(messages, tools);

            if (response.getChoices() != null && response.getChoices().length > 0) {
                DeepSeekLLMUtil.Message responseMessage = response.getChoices()[0].getMessage();

                // 检查是否需要调用函数
                if (responseMessage.getTool_calls() != null && !responseMessage.getTool_calls().isEmpty()) {
                    // 处理函数调用
                    StringBuilder result = new StringBuilder();

                    for (DeepSeekLLMUtil.ToolCall toolCall : responseMessage.getTool_calls()) {
                        String functionName = toolCall.getFunction().getName();
                        Object argumentsObj = toolCall.getFunction().getParameters();
                        String argumentsJson = gson.toJson(argumentsObj);

                        logger.info("执行函数调用: {} 参数: {}", functionName, argumentsJson);

                        String functionResult = executeFunctionCall(functionName, argumentsJson);
                        result.append(functionResult);
                    }

                    return result.toString();
                } else {
                    // 普通对话回复
                    return responseMessage.getContent();
                }
            }

            return "抱歉，我无法处理您的请求，请稍后再试。";

        } catch (Exception e) {
            logger.error("处理用户输入时发生错误", e);
            return "抱歉，系统出现了一些问题，请稍后再试。错误信息：" + e.getMessage();
        }
    }

    /**
     * 执行具体的函数调用
     */
    private String executeFunctionCall(String functionName, String argumentsJson) {
        try {
            JsonObject args = JsonParser.parseString(argumentsJson).getAsJsonObject();

            switch (functionName) {
                case "addMember":
                    return addMember(
                            args.get("name").getAsString(),
                            args.get("phone").getAsString(),
                            args.get("level").getAsString(),
                            args.get("expire").getAsString()
                    );

                case "getMember":
                    return getMember(args.get("id").getAsLong());

                case "updateMember":
                    return updateMember(
                            args.get("id").getAsLong(),
                            args.get("name").getAsString(),
                            args.get("phone").getAsString(),
                            args.get("level").getAsString(),
                            args.get("expire").getAsString()
                    );

                case "deleteMember":
                    return deleteMember(args.get("id").getAsLong());

                case "listMembers":
                    return listMembers();

                default:
                    return "未知的函数调用：" + functionName;
            }

        } catch (Exception e) {
            logger.error("执行函数调用失败: {}", functionName, e);
            return "执行操作时发生错误：" + e.getMessage();
        }
    }

    /**
     * 新增会员
     */
    public String addMember(String name, String phone, String level, String expire) {
        try {
            // 验证输入
            if (name == null || name.trim().isEmpty()) {
                return "会员姓名不能为空，请提供有效的姓名。";
            }

            if (!PHONE_PATTERN.matcher(phone).matches()) {
                return "手机号格式不正确，请提供11位数字的手机号。";
            }

            if (!isValidLevel(level)) {
                return "会员等级不正确，请选择：普通、黄金、钻石。";
            }

            LocalDate expireDate;
            try {
                expireDate = LocalDate.parse(expire);
                if (expireDate.isBefore(LocalDate.now())) {
                    return "到期时间不能是过去的日期，请选择将来的日期。";
                }
            } catch (DateTimeParseException e) {
                return "日期格式不正确，请使用 YYYY-MM-DD 格式，例如：2024-12-31。";
            }

            // 创建会员对象
            Member member = new Member();
            member.setName(name.trim());
            member.setPhone(phone);
            member.setLevel(level);
            member.setExpire(expireDate);

            // 保存会员
            Long id = memberService.addMember(member);

            return String.format("已为您成功新增会员，会员名称为：%s，手机号：%s，等级：%s，到期时间：%s。您可在会员列表中查看、编辑该会员的信息。",
                    name, phone, level, expire);

        } catch (Exception e) {
            logger.error("新增会员失败", e);
            if (e.getMessage().contains("Duplicate entry")) {
                return "该手机号已存在，请使用其他手机号。";
            }
            return "新增会员失败：" + e.getMessage();
        }
    }

    /**
     * 删除会员
     */
    public String deleteMember(Long id) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "会员不存在，无法删除。请检查会员ID是否正确。";
            }

            String memberName = member.getName();
            boolean success = memberService.deleteMember(id);

            if (success) {
                return String.format("已成功删除会员：%s（ID：%d）", memberName, id);
            } else {
                return "删除会员失败，请稍后重试。";
            }

        } catch (Exception e) {
            logger.error("删除会员失败", e);
            return "删除会员失败：" + e.getMessage();
        }
    }

    /**
     * 更新会员信息
     */
    public String updateMember(Long id, String name, String phone, String level, String expire) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "会员不存在，无法更新。请检查会员ID是否正确。";
            }

            // 验证输入
            if (name == null || name.trim().isEmpty()) {
                return "会员姓名不能为空，请提供有效的姓名。";
            }

            if (!PHONE_PATTERN.matcher(phone).matches()) {
                return "手机号格式不正确，请提供11位数字的手机号。";
            }

            if (!isValidLevel(level)) {
                return "会员等级不正确，请选择：普通、黄金、钻石。";
            }

            LocalDate expireDate;
            try {
                expireDate = LocalDate.parse(expire);
            } catch (DateTimeParseException e) {
                return "日期格式不正确，请使用 YYYY-MM-DD 格式，例如：2024-12-31。";
            }

            // 更新会员信息
            member.setName(name.trim());
            member.setPhone(phone);
            member.setLevel(level);
            member.setExpire(expireDate);

            boolean success = memberService.updateMember(member);

            if (success) {
                return String.format("已成功更新会员信息：%s（ID：%d），手机号：%s，等级：%s，到期时间：%s",
                        name, id, phone, level, expire);
            } else {
                return "更新会员信息失败，请稍后重试。";
            }

        } catch (Exception e) {
            logger.error("更新会员失败", e);
            if (e.getMessage().contains("Duplicate entry")) {
                return "该手机号已被其他会员使用，请使用其他手机号。";
            }
            return "更新会员失败：" + e.getMessage();
        }
    }

    /**
     * 查询单个会员
     */
    public String getMember(Long id) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "未找到该会员，请检查会员ID是否正确。";
            }

            String status = member.getExpire().isBefore(LocalDate.now()) ? "已过期" : "有效";

            return String.format("会员信息：\n" +
                            "ID：%d\n" +
                            "姓名：%s\n" +
                            "手机号：%s\n" +
                            "等级：%s\n" +
                            "到期时间：%s（%s）\n" +
                            "创建时间：%s",
                    member.getId(), member.getName(), member.getPhone(),
                    member.getLevel(), member.getExpire(), status,
                    member.getCreateTime().toString());

        } catch (Exception e) {
            logger.error("查询会员失败", e);
            return "查询会员失败：" + e.getMessage();
        }
    }

    /**
     * 查询所有会员
     */
    public String listMembers() {
        try {
            List<Member> members = memberService.listActiveMembers();

            if (members.isEmpty()) {
                return "当前系统中没有会员数据。";
            }

            StringBuilder result = new StringBuilder();
            result.append("会员列表（共 ").append(members.size()).append(" 名会员）：\n\n");

            for (Member member : members) {
                String status = member.getExpire().isBefore(LocalDate.now()) ? "已过期" : "有效";
                result.append(String.format("ID：%d | 姓名：%s | 手机：%s | 等级：%s | 到期：%s（%s）\n",
                        member.getId(), member.getName(), member.getPhone(),
                        member.getLevel(), member.getExpire(), status));
            }

            return result.toString();

        } catch (Exception e) {
            logger.error("查询会员列表失败", e);
            return "查询会员列表失败：" + e.getMessage();
        }
    }

    /**
     * 验证会员等级是否有效
     */
    private boolean isValidLevel(String level) {
        return "普通".equals(level) || "黄金".equals(level) || "钻石".equals(level);
    }
}
