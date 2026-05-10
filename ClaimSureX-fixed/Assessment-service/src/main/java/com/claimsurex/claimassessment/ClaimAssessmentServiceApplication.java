package com.claimsurex.claimassessment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableFeignClients
public class ClaimAssessmentServiceApplication {

	public static void main(String[] args) {

		SpringApplication.run(ClaimAssessmentServiceApplication.class, args);
	}

}
