package de.grone.urlaubsAntrag.dto;

public record LeaveBalanceResponse (
        Long traineeId,
        int year,
        int entitlement,
        int approvedDays,
        int pendingDays,
        int remainingDays) {
}
