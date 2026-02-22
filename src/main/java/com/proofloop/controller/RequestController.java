package com.proofloop.controller;

import com.proofloop.dto.ActionRequestDTO;
import com.proofloop.dto.CreateRequestDTO;
import com.proofloop.entity.Request;
import com.proofloop.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {
    
    private final RequestService requestService;
    
    @PostMapping
    public ResponseEntity<Request> createRequest(@Valid @RequestBody CreateRequestDTO dto) {
        return ResponseEntity.ok(requestService.createRequest(dto));
    }
    
    @GetMapping("/mine")
    public ResponseEntity<List<Request>> getMyRequests() {
        return ResponseEntity.ok(requestService.getMyRequests());
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<Request>> getPendingRequests() {
        return ResponseEntity.ok(requestService.getPendingRequests());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Request> getRequestById(@PathVariable String id) {
        return ResponseEntity.ok(requestService.getRequestById(id));
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<Request> approveRequest(
            @PathVariable String id,
            @RequestBody ActionRequestDTO dto) {
        return ResponseEntity.ok(requestService.approveRequest(id, dto));
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<Request> rejectRequest(
            @PathVariable String id,
            @RequestBody ActionRequestDTO dto) {
        return ResponseEntity.ok(requestService.rejectRequest(id, dto));
    }
}
