package com.proofloop.repository;

import com.proofloop.entity.Workflow;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowRepository extends MongoRepository<Workflow, String> {
    
    List<Workflow> findByCreatedBy(String createdBy);
}
