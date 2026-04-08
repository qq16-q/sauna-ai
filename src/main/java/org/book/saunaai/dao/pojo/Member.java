package org.book.saunaai.dao.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sauna_member")
public class Member {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String phone;
    private String level;  // 普通/黄金/钻石
    private LocalDate expire;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_del")
    private Integer isDel;  // 0-未删除, 1-已删除
}
