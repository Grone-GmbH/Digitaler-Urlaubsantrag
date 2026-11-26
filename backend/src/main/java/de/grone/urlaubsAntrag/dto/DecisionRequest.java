package de.grone.urlaubsAntrag.dto;

import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @Size(max = 500, message = "Begründung darf höchstens 500 Zeichen lang sein") String reason) {
}
