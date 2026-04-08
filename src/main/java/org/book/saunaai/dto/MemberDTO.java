package org.book.saunaai.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberDTO {
    private Long id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Pattern(regexp = "普通|黄金|钻石", message = "会员等级不合法")
    private String level;

    @Future(message = "有效期必须是将来的日期")
    private LocalDate expire;
}
