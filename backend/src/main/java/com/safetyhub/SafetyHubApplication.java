package com.safetyhub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.safetyhub.mapper")
public class SafetyHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(SafetyHubApplication.class, args);
    }
}
