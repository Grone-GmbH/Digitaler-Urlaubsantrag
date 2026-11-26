package de.grone.urlaubsAntrag.dto;

import de.grone.urlaubsAntrag.model.Role;

public record LoginResponse(String token, String tokenType, String username, String fullName, Role role) {
}
