package com.proofloop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateWorkflowRequest {
    
    @NotBlank(message = "Workflow name is required")
    private String name;
    
    private String description;
    
    @NotEmpty(message = "Workflow must have at least one step")
    @Valid
    private List<WorkflowStepDTO> steps;
}
