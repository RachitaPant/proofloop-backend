package com.proofloop.config;

import com.proofloop.entity.*;
import com.proofloop.repository.UserRepository;
import com.proofloop.repository.WorkflowRepository;
import com.proofloop.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {
    
    private final UserRepository userRepository;
    private final WorkflowRepository workflowRepository;
    private final RequestRepository requestRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    @Profile("!prod")
    public CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Database already seeded, skipping...");
                return;
            }
            
            log.info("Seeding database with demo data...");
            
            // Create demo users
            User admin = User.builder()
                    .name("Admin User")
                    .email("admin@proofloop.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            admin = userRepository.save(admin);
            
            User reviewer = User.builder()
                    .name("Reviewer User")
                    .email("reviewer@proofloop.com")
                    .passwordHash(passwordEncoder.encode("reviewer123"))
                    .role(Role.REVIEWER)
                    .build();
            reviewer = userRepository.save(reviewer);
            
            User user = User.builder()
                    .name("Regular User")
                    .email("user@proofloop.com")
                    .passwordHash(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build();
            user = userRepository.save(user);
            
            // Create demo workflows
            Workflow projectApproval = Workflow.builder()
                    .name("Project Approval")
                    .description("Multi-stage project approval workflow")
                    .createdBy(admin.getId())
                    .steps(Arrays.asList(
                            WorkflowStep.builder()
                                    .stepIndex(0)
                                    .stepName("Initial Review")
                                    .requiredRole(Role.REVIEWER)
                                    .build(),
                            WorkflowStep.builder()
                                    .stepIndex(1)
                                    .stepName("Final Approval")
                                    .requiredRole(Role.ADMIN)
                                    .build()
                    ))
                    .build();
            projectApproval = workflowRepository.save(projectApproval);
            
            Workflow documentApproval = Workflow.builder()
                    .name("Document Approval")
                    .description("Simple document approval workflow")
                    .createdBy(admin.getId())
                    .steps(Arrays.asList(
                            WorkflowStep.builder()
                                    .stepIndex(0)
                                    .stepName("Manager Review")
                                    .requiredRole(Role.REVIEWER)
                                    .build()
                    ))
                    .build();
            documentApproval = workflowRepository.save(documentApproval);
            
            // Create demo requests
            Request request1 = Request.builder()
                    .title("New Feature Proposal")
                    .description("Proposal to add user authentication to the system")
                    .workflowId(projectApproval.getId())
                    .workflowName(projectApproval.getName())
                    .createdBy(user.getId())
                    .createdByName(user.getName())
                    .currentStep(0)
                    .status(RequestStatus.PENDING)
                    .history(new ArrayList<>())
                    .updatedAt(Instant.now())
                    .build();
            requestRepository.save(request1);
            
            Request request2 = Request.builder()
                    .title("Budget Request Q1 2025")
                    .description("Request for additional budget allocation")
                    .workflowId(documentApproval.getId())
                    .workflowName(documentApproval.getName())
                    .createdBy(user.getId())
                    .createdByName(user.getName())
                    .currentStep(0)
                    .status(RequestStatus.IN_REVIEW)
                    .history(new ArrayList<>())
                    .updatedAt(Instant.now())
                    .build();
            requestRepository.save(request2);
            
            log.info("Database seeded successfully!");
            log.info("Demo credentials:");
            log.info("Admin: admin@proofloop.com / admin123");
            log.info("Reviewer: reviewer@proofloop.com / reviewer123");
            log.info("User: user@proofloop.com / user123");
        };
    }
}
