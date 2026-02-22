package com.proofloop.service;

import com.proofloop.dto.AnalyticsResponse;
import com.proofloop.entity.RequestStatus;
import com.proofloop.repository.RequestRepository;
import com.proofloop.repository.UserRepository;
import com.proofloop.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final RequestRepository requestRepository;
    private final WorkflowRepository workflowRepository;
    private final UserRepository userRepository;
    
    public AnalyticsResponse getAnalytics() {
        return AnalyticsResponse.builder()
                .totalRequests(requestRepository.count())
                .pendingRequests(requestRepository.countByStatus(RequestStatus.PENDING))
                .inReviewRequests(requestRepository.countByStatus(RequestStatus.IN_REVIEW))
                .approvedRequests(requestRepository.countByStatus(RequestStatus.APPROVED))
                .rejectedRequests(requestRepository.countByStatus(RequestStatus.REJECTED))
                .totalWorkflows(workflowRepository.count())
                .totalUsers(userRepository.count())
                .build();
    }
}
