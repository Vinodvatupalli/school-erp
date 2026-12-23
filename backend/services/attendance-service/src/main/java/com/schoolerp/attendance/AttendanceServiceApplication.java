package com.schoolerp.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.attendance", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.attendance", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.attendance", "com.schoolerp.common.events"})
@EnableScheduling
public class AttendanceServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AttendanceServiceApplication.class, args);
    }
}
