package com.ecommerce.ops;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@MapperScan("com.ecommerce.ops.mapper")
@EnableScheduling
public class EcommerceOpsApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceOpsApplication.class, args);
    }
}