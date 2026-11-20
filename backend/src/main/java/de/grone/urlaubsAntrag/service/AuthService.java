package de.grone.urlaubsAntrag.service;

import de.grone.urlaubsAntrag.dto.LoginRequest;
import de.grone.urlaubsAntrag.dto.LoginResponse;
import de.grone.urlaubsAntrag.model.AppUser;
import de.grone.urlaubsAntrag.repository.AppUserRepository;
import de.grone.urlaubsAntrag.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository users;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository users, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        // wirft BadCredentialsException (-> 401), wenn Benutzername oder Passwort nicht stimmen
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        AppUser user = users.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Ungültige Anmeldedaten"));

        return new LoginResponse(jwtService.generateToken(user), "Bearer",
                user.getUsername(), user.getFullName(), user.getRole());
    }
}
