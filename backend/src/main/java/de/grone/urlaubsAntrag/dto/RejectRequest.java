package de.grone.urlaubsAntrag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Begründung beim ablehnen */
public record RejectRequest(
        @NotBlank(message = "Bei einer Ablehnung ist eine Begründung erforderlich")
        @Size(max = 500, message = "Begründung darf höchstens 500 Zeichen lang sein")
        String reason) {
}
