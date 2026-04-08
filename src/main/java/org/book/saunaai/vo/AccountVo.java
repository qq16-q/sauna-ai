package org.book.saunaai.vo;

import lombok.Data;

@Data
public class AccountVo {
    private Integer id;
    private String user;
    private String role;

    private String token;

    private String updateTime;
}
