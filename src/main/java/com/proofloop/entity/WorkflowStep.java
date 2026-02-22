package com.proofloop.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStep {

    private int stepIndex;

    private String stepName;

    private Role requiredRole;

    // NEW: Number of approvals required for this step (default 1 for backward
    // compatibility)
    @Builder.Default
    private int requiredApprovals = 1;

    // NEW: SLA in hours - if null, no SLA tracking
    private Integer slaHours;
}
