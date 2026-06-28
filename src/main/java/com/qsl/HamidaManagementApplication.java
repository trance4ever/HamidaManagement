package com.qsl;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.qsl.mapper")
public class HamidaManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(HamidaManagementApplication.class, args);
    }

}
