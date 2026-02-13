package com.example.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
public class SpringSmsFeignProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringSmsFeignProjectApplication.class, args);
    }

}
