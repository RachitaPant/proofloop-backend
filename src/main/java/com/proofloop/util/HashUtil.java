package com.proofloop.util;

import com.proofloop.entity.ActionType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

@Component
public class HashUtil {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final String GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

    /**
     * Compute SHA-256 hash for a request action
     * 
     * @param stepIndex    The workflow step index
     * @param action       The action type (APPROVED/REJECTED)
     * @param actedBy      User ID who took the action
     * @param comment      Optional comment
     * @param timestamp    When the action occurred
     * @param previousHash Hash of the previous action in the chain
     * @return Hexadecimal hash string
     */
    public String computeHash(
            int stepIndex,
            ActionType action,
            String actedBy,
            String comment,
            Instant timestamp,
            String previousHash) {
        // Concatenate all action data
        String data = String.format(
                "%d|%s|%s|%s|%s|%s",
                stepIndex,
                action.name(),
                actedBy,
                comment != null ? comment : "",
                timestamp.toString(),
                previousHash);

        return hashString(data);
    }

    /**
     * Get the genesis hash (used for the first action in a chain)
     */
    public String getGenesisHash() {
        return GENESIS_HASH;
    }

    /**
     * Hash a string using SHA-256
     */
    private String hashString(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Convert byte array to hexadecimal string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Verify the integrity of an action's hash
     */
    public boolean verifyHash(
            int stepIndex,
            ActionType action,
            String actedBy,
            String comment,
            Instant timestamp,
            String previousHash,
            String expectedHash) {
        String computedHash = computeHash(stepIndex, action, actedBy, comment, timestamp, previousHash);
        return computedHash.equals(expectedHash);
    }
}
