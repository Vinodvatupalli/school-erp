package com.schoolerp.audit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.audit", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.audit", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.audit", "com.schoolerp.common.events"})
public class AuditServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuditServiceApplication.class, args);
    }
}
