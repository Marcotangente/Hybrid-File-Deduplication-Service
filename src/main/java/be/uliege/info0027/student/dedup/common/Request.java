package be.uliege.info0027.student.dedup.common;

/**
 * Represents a request for the FileDedupApi.
 */
public record Request(ActionType actionType, ScanType scanType, String path, String userId) {}

