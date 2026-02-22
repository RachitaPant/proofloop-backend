package com.proofloop.service;

import com.proofloop.entity.Request;
import com.proofloop.entity.RequestStatus;
import com.proofloop.entity.Role;
import com.proofloop.entity.Workflow;
import com.proofloop.entity.WorkflowStep;
import com.proofloop.repository.RequestRepository;
import com.proofloop.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlaEscalationService {

    private final RequestRepository requestRepository;
    private final WorkflowRepository workflowRepository;

    /**
     * Scheduled job that runs every hour to check for SLA breaches
     * Escalates requests to ADMIN when SLA is exceeded
     */
    @Scheduled(fixedRate = 3600000) // Run every hour (3600000 ms)
    public void checkAndEscalateRequests() {
        log.info("Starting SLA escalation check...");

        // Find all active requests (PENDING or IN_REVIEW)
        List<Request> activeRequests = requestRepository.findByStatus(RequestStatus.PENDING);
        activeRequests.addAll(requestRepository.findByStatus(RequestStatus.IN_REVIEW));

        int escalatedCount = 0;

        for (Request request : activeRequests) {
            if (request.isEscalated()) {
                continue; // Already escalated, skip
            }

            try {
                if (checkAndEscalateIfNeeded(request)) {
                    escalatedCount++;
                }
            } catch (Exception e) {
                log.error("Error processing request {} for SLA escalation: {}",
                        request.getId(), e.getMessage());
            }
        }

        log.info("SLA escalation check completed. Escalated {} requests.", escalatedCount);
    }

    /**
     * Check if a single request needs escalation and escalate if needed
     * 
     * @return true if request was escalated
     */
    private boolean checkAndEscalateIfNeeded(Request request) {
        // Get the workflow
        Workflow workflow = workflowRepository.findById(request.getWorkflowId())
                .orElse(null);

        if (workflow == null || request.getCurrentStep() >= workflow.getSteps().size()) {
            return false;
        }

        WorkflowStep currentStep = workflow.getSteps().get(request.getCurrentStep());

        // Check if step has SLA defined
        if (currentStep.getSlaHours() == null || currentStep.getSlaHours() <= 0) {
            return false; // No SLA for this step
        }

        // Get when the current step started
        Instant stepStartTime = request.getStepStartTimes().get(request.getCurrentStep());
        if (stepStartTime == null) {
            // Fallback to request creation time for first step
            stepStartTime = request.getCreatedAt();
        }

        // Calculate time elapsed
        Duration elapsed = Duration.between(stepStartTime, Instant.now());
        long hoursElapsed = elapsed.toHours();

        // Check if SLA is breached
        if (hoursElapsed > currentStep.getSlaHours()) {
            log.warn("SLA breach detected for request {} at step {}. Elapsed: {} hours, SLA: {} hours",
                    request.getId(), request.getCurrentStep(), hoursElapsed, currentStep.getSlaHours());

            // Escalate to ADMIN
            request.setEscalated(true);
            request.setOriginalRequiredRole(currentStep.getRequiredRole());

            // Update the workflow step's required role to ADMIN
            currentStep.setRequiredRole(Role.ADMIN);
            workflow.getSteps().set(request.getCurrentStep(), currentStep);

            // Save both workflow and request
            workflowRepository.save(workflow);
            requestRepository.save(request);

            log.info("Request {} escalated to ADMIN due to SLA breach", request.getId());
            return true;
        }

        return false;
    }

    /**
     * Manual trigger for testing purposes
     */
    public void triggerEscalationCheck() {
        checkAndEscalateRequests();
    }
}
