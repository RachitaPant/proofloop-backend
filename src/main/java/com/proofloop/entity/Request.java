package com.proofloop.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "requests")
public class Request {

    @Id
    private String id;

    private String title;

    private String description;

    private String workflowId;

    private String workflowName;

    private String createdBy;

    private String createdByName;

    private int currentStep;

    private RequestStatus status;

    @Builder.Default
    private List<RequestAction> history = new ArrayList<>();

    @CreatedDate
    private Instant createdAt;

    private Instant updatedAt;

    // NEW: Track approvals per step - Map<stepIndex, Set<userId>>
    @Builder.Default
    private Map<Integer, Set<String>> stepApprovals = new HashMap<>();

    // NEW: Track when each step started for SLA calculation
    @Builder.Default
    private Map<Integer, Instant> stepStartTimes = new HashMap<>();

    // NEW: Track if request has been escalated
    @Builder.Default
    private boolean escalated = false;

    // NEW: Original role before escalation (if escalated)
    private Role originalRequiredRole;
}
