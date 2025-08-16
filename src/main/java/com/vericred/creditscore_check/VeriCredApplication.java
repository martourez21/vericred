package com.vericred.creditscore_check;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableJpaRepositories
@EnableRedisRepositories
@EnableScheduling
@SpringBootApplication
public class VeriCredApplication {
    public static void main(String[] args) {
        SpringApplication.run(VeriCredApplication.class, args);
    }
}
