package com.schoolerp.tenant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.tenant", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.tenant", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.tenant", "com.schoolerp.common.events"})
@EnableScheduling
public class TenantServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TenantServiceApplication.class, args);
    }
}
