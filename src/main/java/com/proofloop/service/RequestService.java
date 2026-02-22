package com.proofloop.service;

import com.proofloop.dto.ActionRequestDTO;
import com.proofloop.dto.CreateRequestDTO;
import com.proofloop.entity.*;
import com.proofloop.exception.BadRequestException;
import com.proofloop.exception.ResourceNotFoundException;
import com.proofloop.repository.RequestRepository;
import com.proofloop.repository.UserRepository;
import com.proofloop.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final RequestRepository requestRepository;
    private final WorkflowRepository workflowRepository;
    private final UserRepository userRepository;

    public Request createRequest(CreateRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Workflow workflow = workflowRepository.findById(dto.getWorkflowId())
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));

        Request request = Request.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .workflowId(workflow.getId())
                .workflowName(workflow.getName())
                .createdBy(user.getId())
                .createdByName(user.getName())
                .currentStep(0)
                .status(RequestStatus.PENDING)
                .history(new ArrayList<>())
                .updatedAt(Instant.now())
                .build();

        return requestRepository.save(request);
    }

    public List<Request> getMyRequests() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return requestRepository.findByCreatedBy(user.getId());
    }

    public List<Request> getPendingRequests() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Request> allPending = requestRepository.findByStatus(RequestStatus.PENDING);
        List<Request> allInReview = requestRepository.findByStatus(RequestStatus.IN_REVIEW);

        List<Request> combined = new ArrayList<>();
        combined.addAll(allPending);
        combined.addAll(allInReview);

        // Filter requests where current step requires user's role
        return combined.stream()
                .filter(request -> {
                    Workflow workflow = workflowRepository.findById(request.getWorkflowId()).orElse(null);
                    if (workflow == null || workflow.getSteps().isEmpty()) {
                        return false;
                    }
                    if (request.getCurrentStep() >= workflow.getSteps().size()) {
                        return false;
                    }
                    WorkflowStep currentStep = workflow.getSteps().get(request.getCurrentStep());
                    return currentStep.getRequiredRole() == user.getRole();
                })
                .toList();
    }

    public Request getRequestById(String id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
    }

    public Request approveRequest(String requestId, ActionRequestDTO dto) {
        return processRequest(requestId, ActionType.APPROVED, dto.getComment());
    }

    public Request rejectRequest(String requestId, ActionRequestDTO dto) {
        return processRequest(requestId, ActionType.REJECTED, dto.getComment());
    }

    private Request processRequest(String requestId, ActionType actionType, String comment) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (request.getStatus() == RequestStatus.APPROVED ||
                request.getStatus() == RequestStatus.REJECTED) {
            throw new BadRequestException("Request already finalized");
        }

        Workflow workflow = workflowRepository.findById(request.getWorkflowId())
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));

        if (request.getCurrentStep() >= workflow.getSteps().size()) {
            throw new BadRequestException("Invalid workflow step");
        }

        WorkflowStep currentStep = workflow.getSteps().get(request.getCurrentStep());

        if (currentStep.getRequiredRole() != user.getRole()) {
            throw new BadRequestException("User role does not match required role for this step");
        }

        // Record the action
        RequestAction action = RequestAction.builder()
                .stepIndex(request.getCurrentStep())
                .action(actionType)
                .actedBy(user.getId())
                .actedByName(user.getName())
                .comment(comment)
                .timestamp(Instant.now())
                .build();

        request.getHistory().add(action);
        request.setUpdatedAt(Instant.now());

        if (actionType == ActionType.REJECTED) {
            request.setStatus(RequestStatus.REJECTED);
        } else {
            // Move to next step
            int nextStep = request.getCurrentStep() + 1;
            if (nextStep >= workflow.getSteps().size()) {
                // All steps completed
                request.setStatus(RequestStatus.APPROVED);
            } else {
                request.setCurrentStep(nextStep);
                request.setStatus(RequestStatus.IN_REVIEW);
            }
        }

        return requestRepository.save(request);
    }

    public List<Request> getAllRequests() {
        return requestRepository.findAll();
    }
}
