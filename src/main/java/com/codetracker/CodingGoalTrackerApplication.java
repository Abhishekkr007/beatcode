package com.codetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CodingGoalTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodingGoalTrackerApplication.class, args);
    }
}
