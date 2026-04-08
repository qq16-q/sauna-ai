package org.book.saunaai.dao.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("blog_account")
public class Account {
    @TableId(value = "uid", type = IdType.AUTO)
    private Integer uid;
    private String user;
    private String password;
    private String role;
}
