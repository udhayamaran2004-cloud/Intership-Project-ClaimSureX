package com.claimsurex.fraudchecks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FraudCheckServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FraudCheckServiceApplication.class, args);
    }

}
