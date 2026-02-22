package com.proofloop.dto;

import com.proofloop.entity.Role;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStepDTO {

    @NotNull(message = "Step index is required")
    private Integer stepIndex;

    @NotBlank(message = "Step name is required")
    private String stepName;

    @NotNull(message = "Required role is required")
    private Role requiredRole;

    // NEW: Number of approvals needed (default 1)
    @Min(value = 1, message = "Required approvals must be at least 1")
    @Builder.Default
    private Integer requiredApprovals = 1;

    // NEW: SLA in hours (optional)
    @Min(value = 1, message = "SLA hours must be at least 1 if specified")
    private Integer slaHours;
}
