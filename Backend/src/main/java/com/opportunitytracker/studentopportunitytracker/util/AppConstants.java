package com.opportunitytracker.studentopportunitytracker.util;

import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;

import java.util.Set;

public final class AppConstants {

    public static final Set<String> OPPORTUNITY_TYPES = Set.of(
            "INTERNSHIP", "WORKSHOP", "HACKATHON", "CERTIFICATION", "COMPETITION"
    );

    public static final Set<String> APPLICATION_STATUSES = Set.of(
            "INTERESTED", "APPLIED", "SHORTLISTED", "COMPLETED"
    );

    public static final Set<String> DEADLINE_FILTERS = Set.of(
            "ALL", "NEXT_7_DAYS", "NEXT_30_DAYS", "LATER", "EXPIRED"
    );

    private AppConstants() {
    }

    public static String requireType(String type) {
        if (type == null || type.isBlank()) {
            throw new BadRequestException("Type must be valid.");
        }
        String normalized = type.trim().toUpperCase();
        if (!OPPORTUNITY_TYPES.contains(normalized)) {
            throw new BadRequestException("Type must be valid.");
        }
        return normalized;
    }

    public static String requireStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new BadRequestException("Application status must be valid.");
        }
        String normalized = status.trim().toUpperCase();
        if (!APPLICATION_STATUSES.contains(normalized)) {
            throw new BadRequestException("Application status must be valid.");
        }
        return normalized;
    }

    public static String normalizeDeadlineFilter(String deadline) {
        if (deadline == null || deadline.isBlank()) {
            return "ALL";
        }
        String normalized = deadline.trim().toUpperCase().replace(' ', '_');
        if (!DEADLINE_FILTERS.contains(normalized)) {
            throw new BadRequestException("Deadline filter must be valid.");
        }
        return normalized;
    }
}
