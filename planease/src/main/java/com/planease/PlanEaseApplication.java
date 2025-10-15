package com.planease;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlanEaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlanEaseApplication.class, args);
    }
}
