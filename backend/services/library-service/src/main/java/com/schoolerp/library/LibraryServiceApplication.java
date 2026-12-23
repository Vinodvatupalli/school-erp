package com.schoolerp.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.schoolerp.library", "com.schoolerp.common"})
@EntityScan(basePackages = {"com.schoolerp.library", "com.schoolerp.common.events"})
@EnableJpaRepositories(basePackages = {"com.schoolerp.library", "com.schoolerp.common.events"})
@EnableScheduling
public class LibraryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryServiceApplication.class, args);
    }
}
