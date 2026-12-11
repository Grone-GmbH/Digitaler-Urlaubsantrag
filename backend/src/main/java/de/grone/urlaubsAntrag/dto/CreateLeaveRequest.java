package de.grone.urlaubsAntrag.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateLeaveRequest(
        @NotNull(message = "Startdatum ist erforderlich")
        @FutureOrPresent(message = "Startdatum darf nicht in der Vergangenheit liegen")
        LocalDate startDate,

        @NotNull(message = "Enddatum ist erforderlich")
        @FutureOrPresent(message = "Enddatum darf nicht in der Vergangenheit liegen")
        LocalDate endDate) {
}
