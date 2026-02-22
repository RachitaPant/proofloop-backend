package com.proofloop.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "workflows")
public class Workflow {
    
    @Id
    private String id;
    
    private String name;
    
    private String description;
    
    private String createdBy;
    
    private List<WorkflowStep> steps;
    
    @CreatedDate
    private Instant createdAt;
}
