package org.book.saunaai.service;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;
import org.book.saunaai.dao.pojo.Member;


/**
 * 会员管理助手业务工具
 */
@Component
@RequiredArgsConstructor
public class MemberAssistantTools {
    private static final Logger logger = LoggerFactory.getLogger(MemberAssistantTools.class);

    private final MemberService memberService;

    // 手机号正则表达式
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Tool(name = "addMember", value = "新增会员，请确认所有参数，如果参数缺失则提示补充，用户确认参数无误后执行创建")
    public String addMember(@P(value = "会员姓名") String name,
                            @P(value = "手机号，11位数字") String phone,
                            @P(value = "会员等级，只能是：普通、黄金、钻石") String level,
                            @P(value = "到期时间，格式：YYYY-MM-DD") String expire) {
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

            return String.format("✅ 已为您成功新增会员！\n" +
                            "会员信息：\n" +
                            "- 姓名：%s\n" +
                            "- 手机号：%s\n" +
                            "- 等级：%s\n" +
                            "- 到期时间：%s\n" +
                            "- 会员ID：%d\n" +
                            "您可在会员列表中查看、编辑该会员的信息。",
                    name, phone, level, expire, id);

        } catch (Exception e) {
            logger.error("新增会员失败", e);
            if (e.getMessage().contains("Duplicate entry")) {
                return "❌ 该手机号已存在，请使用其他手机号。";
            }
            return "❌ 新增会员失败：" + e.getMessage();
        }
    }

    @Tool(name = "getMember", value = "查询单个会员信息")
    public String getMember(@P(value = "会员ID") Long id) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "❌ 未找到该会员，请检查会员ID是否正确。";
            }

            String status = member.getExpire().isBefore(LocalDate.now()) ? "已过期" : "有效";

            return String.format("📋 会员信息：\n" +
                            "- ID：%d\n" +
                            "- 姓名：%s\n" +
                            "- 手机号：%s\n" +
                            "- 等级：%s\n" +
                            "- 到期时间：%s（%s）\n" +
                            "- 创建时间：%s",
                    member.getId(), member.getName(), member.getPhone(),
                    member.getLevel(), member.getExpire(), status,
                    member.getCreateTime().toString());

        } catch (Exception e) {
            logger.error("查询会员失败", e);
            return "❌ 查询会员失败：" + e.getMessage();
        }
    }

    @Tool(name = "updateMember", value = "更新会员信息，请确认所有参数，如果参数缺失则提示补充")
    public String updateMember(@P(value = "会员ID") Long id,
                               @P(value = "会员姓名") String name,
                               @P(value = "手机号，11位数字") String phone,
                               @P(value = "会员等级，只能是：普通、黄金、钻石") String level,
                               @P(value = "到期时间，格式：YYYY-MM-DD") String expire) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "❌ 会员不存在，无法更新。请检查会员ID是否正确。";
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
                return String.format("✅ 已成功更新会员信息！\n" +
                                "更新后的信息：\n" +
                                "- 姓名：%s\n" +
                                "- 手机号：%s\n" +
                                "- 等级：%s\n" +
                                "- 到期时间：%s\n" +
                                "- 会员ID：%d",
                        name, phone, level, expire, id);
            } else {
                return "❌ 更新会员信息失败，请稍后重试。";
            }

        } catch (Exception e) {
            logger.error("更新会员失败", e);
            if (e.getMessage().contains("Duplicate entry")) {
                return "❌ 该手机号已被其他会员使用，请使用其他手机号。";
            }
            return "❌ 更新会员失败：" + e.getMessage();
        }
    }

    @Tool(name = "deleteMember", value = "删除会员")
    public String deleteMember(@P(value = "会员ID") Long id) {
        try {
            Member member = memberService.getMemberById(id);
            if (member == null) {
                return "❌ 会员不存在，无法删除。请检查会员ID是否正确。";
            }

            String memberName = member.getName();
            boolean success = memberService.deleteMember(id);

            if (success) {
                return String.format("✅ 已成功删除会员：%s（ID：%d）", memberName, id);
            } else {
                return "❌ 删除会员失败，请稍后重试。";
            }

        } catch (Exception e) {
            logger.error("删除会员失败", e);
            return "❌ 删除会员失败：" + e.getMessage();
        }
    }

    @Tool(name = "listMembers", value = "查询所有会员列表")
    public String listMembers() {
        try {
            List<Member> members = memberService.listActiveMembers();

            if (members.isEmpty()) {
                return "📋 当前系统中没有会员数据。";
            }

            StringBuilder result = new StringBuilder();
            result.append("📋 会员列表（共 ").append(members.size()).append(" 名会员）：\n\n");

            for (Member member : members) {
                String status = member.getExpire().isBefore(LocalDate.now()) ? "已过期" : "有效";
                result.append(String.format("🔹 ID：%d | 姓名：%s | 手机：%s | 等级：%s | 到期：%s（%s）\n",
                        member.getId(), member.getName(), member.getPhone(),
                        member.getLevel(), member.getExpire(), status));
            }

            return result.toString();

        } catch (Exception e) {
            logger.error("查询会员列表失败", e);
            return "❌ 查询会员列表失败：" + e.getMessage();
        }
    }

    /**
     * 验证会员等级是否有效
     */
    private boolean isValidLevel(String level) {
        return "普通".equals(level) || "黄金".equals(level) || "钻石".equals(level);
    }
}
