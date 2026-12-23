package com.schoolerp.reporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.reporting", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.reporting", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.reporting", "com.schoolerp.common.events"})
public class ReportingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReportingServiceApplication.class, args);
    }
}
