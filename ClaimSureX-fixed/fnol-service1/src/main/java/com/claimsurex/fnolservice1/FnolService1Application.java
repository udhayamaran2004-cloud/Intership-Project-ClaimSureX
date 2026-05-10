package com.claimsurex.fnolservice1;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FnolService1Application {

    public static void main(String[] args) {
        SpringApplication.run(FnolService1Application.class, args);
    }

}
