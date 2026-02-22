package com.proofloop.repository;

import com.proofloop.entity.Request;
import com.proofloop.entity.RequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestRepository extends MongoRepository<Request, String> {
    
    List<Request> findByCreatedBy(String createdBy);
    
    List<Request> findByStatus(RequestStatus status);
    
    List<Request> findByWorkflowId(String workflowId);
    
    long countByStatus(RequestStatus status);
}
