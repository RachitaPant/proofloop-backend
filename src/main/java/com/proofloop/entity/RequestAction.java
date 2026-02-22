package com.proofloop.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestAction {

    private int stepIndex;

    private ActionType action;

    private String actedBy;

    private String actedByName;

    private String comment;

    private Instant timestamp;

    // NEW: Hash chain for tamper-evident audit log
    private String previousHash;

    private String currentHash;
}
