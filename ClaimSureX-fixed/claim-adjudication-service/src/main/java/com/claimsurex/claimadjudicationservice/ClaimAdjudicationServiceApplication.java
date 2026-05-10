package com.claimsurex.claimadjudicationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableFeignClients

public class ClaimAdjudicationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimAdjudicationServiceApplication.class, args);
    }

}
