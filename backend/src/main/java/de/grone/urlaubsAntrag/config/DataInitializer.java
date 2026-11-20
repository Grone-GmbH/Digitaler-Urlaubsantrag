package de.grone.urlaubsAntrag.config;

import de.grone.urlaubsAntrag.model.AppUser;
import de.grone.urlaubsAntrag.model.Role;
import de.grone.urlaubsAntrag.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/*
* Testbenutzer (nur für Probe)
*
*/
@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if(users.count() > 0) {
            return;
        }
        users.save(new AppUser("admin", passwordEncoder.encode("Admin123!"),"Teo Admin"), Role.ADMIN, 30));
        users.save(new AppUser("ausbilder", passwordEncoder.encode("Ausbilder123!"), "Harun Ausbilder", Role.TRAINER, 30));
        users.save(new AppUser("azubi1", passwordEncoder.encode("Azubi123!"), "Van Azubi", Role.TRAINEE, 30));
        users.save(new AppUser("azubi2", passwordEncoder.encode("Azubi123!"), "Jason Azubi", Role.TRAINEE, 28));
    }
}
