package com.claimsurex.settlementpaymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableFeignClients
public class SettlementPaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SettlementPaymentServiceApplication.class, args);
    }
}