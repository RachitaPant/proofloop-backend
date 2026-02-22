package com.proofloop.controller;

import com.proofloop.dto.CreateWorkflowRequest;
import com.proofloop.entity.Workflow;
import com.proofloop.service.WorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {
    
    private final WorkflowService workflowService;
    
    @PostMapping
    public ResponseEntity<Workflow> createWorkflow(@Valid @RequestBody CreateWorkflowRequest request) {
        return ResponseEntity.ok(workflowService.createWorkflow(request));
    }
    
    @GetMapping
    public ResponseEntity<List<Workflow>> getAllWorkflows() {
        return ResponseEntity.ok(workflowService.getAllWorkflows());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflowById(@PathVariable String id) {
        return ResponseEntity.ok(workflowService.getWorkflowById(id));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflow(@PathVariable String id) {
        workflowService.deleteWorkflow(id);
        return ResponseEntity.noContent().build();
    }
}
