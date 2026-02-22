package com.proofloop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableMongoAuditing
@EnableScheduling // NEW: Enable scheduled tasks for SLA escalation
public class ProofLoopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProofLoopApplication.class, args);
    }
}
