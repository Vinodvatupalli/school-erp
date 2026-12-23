package com.schoolerp.exam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.exam", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.exam", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.exam", "com.schoolerp.common.events"})
@EnableScheduling
public class ExamServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExamServiceApplication.class, args);
    }
}
