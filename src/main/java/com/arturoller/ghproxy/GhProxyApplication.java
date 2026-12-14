package com.arturoller.ghproxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.arturoller.ghproxy.repository")
public class GhProxyApplication {
    public static void main(String[] args) {
        SpringApplication.run(GhProxyApplication.class, args);
    }
}