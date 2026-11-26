package de.grone.urlaubsAntrag.dto;

import de.grone.urlaubsAntrag.model.LeaveRequest;
import de.grone.urlaubsAntrag.model.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveRequestResponse(
        Long id,
        Long traineeId,
        String traineeName,
        LocalDate startDate,
        LocalDate endDate,
        int days,
        LeaveStatus status,
        String decisionReason,
        String decideBy,
        LocalDateTime createdAt,
        LocalDateTime decidedAt) {

    public static LeaveRequestResponse from(LeaveRequest r) {
        return new LeaveRequestResponse(
                r.getId(),
                r.getTrainee().getId(),
                r.getTrainee().getFullName(),
                r.getStartDate(),
                r.getEndDate(),
                r.getDays(),
                r.getStatus(),
                r.getDecisionReason(),
                r.getDecidedBy() == null ? null : r.getDecidedBy().getFullName(),
                r.getCreatedAt(),
                r.getDecidedAt());
    }
}
