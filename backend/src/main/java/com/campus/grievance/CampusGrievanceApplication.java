package com.campus.grievance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CampusGrievanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusGrievanceApplication.class, args);
    }
}
