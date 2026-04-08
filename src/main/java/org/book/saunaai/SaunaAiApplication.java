package org.book.saunaai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.book.saunaai.dao.mapper")
public class SaunaAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaunaAiApplication.class, args);
    }

}
