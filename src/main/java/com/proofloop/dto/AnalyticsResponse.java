package com.proofloop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {
    
    private long totalRequests;
    
    private long pendingRequests;
    
    private long inReviewRequests;
    
    private long approvedRequests;
    
    private long rejectedRequests;
    
    private long totalWorkflows;
    
    private long totalUsers;
}
