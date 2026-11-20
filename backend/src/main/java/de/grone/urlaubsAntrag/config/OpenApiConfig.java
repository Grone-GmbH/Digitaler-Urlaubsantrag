package de.grone.urlaubsAntrag.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Konfiguration der OpenAPI-Dokumentation
 * Legt Titel, Version und Art der Versicherung (JWT) fest
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        titel = "Digitaler Urlaubsantrag API",
        version = "1.0",
        description = "REST-API zur Digitalisierung des Urlaubsantrags für Auszubildende bei Grone GmbH"
))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT") //JWT ist ein JSON Web Token
public class OpenApiConfig {
}

/**
 * Token läuft nach Serverablauf ab. User müss nochmal anmelden.
 */