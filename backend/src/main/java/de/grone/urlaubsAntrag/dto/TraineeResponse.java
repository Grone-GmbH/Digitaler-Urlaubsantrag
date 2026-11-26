package de.grone.urlaubsAntrag.dto;

import de.grone.urlaubsAntrag.model.AppUser;

public record TraineeResponse(Long id, String username, String fullName, int annualLeaveDays) {

    public static TraineeResponse from(AppUser user) {
        return new TraineeResponse(user.getId(), user.getUsername(), user.getFullName(), user.getAnnualLeaveDays());
    }
}
