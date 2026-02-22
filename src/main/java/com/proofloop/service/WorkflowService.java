package com.proofloop.service;

import com.proofloop.dto.CreateWorkflowRequest;
import com.proofloop.entity.User;
import com.proofloop.entity.Workflow;
import com.proofloop.entity.WorkflowStep;
import com.proofloop.exception.ResourceNotFoundException;
import com.proofloop.repository.UserRepository;
import com.proofloop.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final UserRepository userRepository;

    public Workflow createWorkflow(CreateWorkflowRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<WorkflowStep> steps = request.getSteps().stream()
                .map(dto -> WorkflowStep.builder()
                        .stepIndex(dto.getStepIndex())
                        .stepName(dto.getStepName())
                        .requiredRole(dto.getRequiredRole())
                        .requiredApprovals(dto.getRequiredApprovals() != null ? dto.getRequiredApprovals() : 1) // NEW
                        .slaHours(dto.getSlaHours()) // NEW
                        .build())
                .collect(Collectors.toList());

        Workflow workflow = Workflow.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(user.getId())
                .steps(steps)
                .build();

        return workflowRepository.save(workflow);
    }

    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }

    public Workflow getWorkflowById(String id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));
    }

    public void deleteWorkflow(String id) {
        if (!workflowRepository.existsById(id)) {
            throw new ResourceNotFoundException("Workflow not found with id: " + id);
        }
        workflowRepository.deleteById(id);
    }
}
