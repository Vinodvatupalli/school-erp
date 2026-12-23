package com.schoolerp.communication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.communication", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.communication", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.communication", "com.schoolerp.common.events"})
@EnableScheduling
public class CommunicationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommunicationServiceApplication.class, args);
    }
}
