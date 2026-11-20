package de.grone.urlaubsAntrag.service;

import de.grone.urlaubsAntrag.dto.LeaveBalanceResponse;
import de.grone.urlaubsAntrag.dto.TraineeResponse;
import de.grone.urlaubsAntrag.exception.ResourceNotFoundException;
import de.grone.urlaubsAntrag.model.AppUser;
import de.grone.urlaubsAntrag.model.Role;
import de.grone.urlaubsAntrag.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Geschäftslogik rund um Auszubildende (Liste und Resturlaub). */
@Service
@Transactional(readOnly = true) // nur lesen, es wird nichts in der Datenbank geändert
public class TraineeService {

    private final AppUserRepository users;
    private final LeaveBalanceService balanceService;

    public TraineeService(AppUserRepository users, LeaveBalanceService balanceService) {
        this.users = users;
        this.balanceService = balanceService;
    }

    /** Alle Auszubildenden (für Ausbilder und Administrator). */
    public List<TraineeResponse> findAllTrainees() {
        return users.findByRole(Role.TRAINEE).stream().map(TraineeResponse::from).toList();
    }

    /** Resturlaub eines Auszubildenden; Azubis dürfen nur ihren eigenen sehen. */
    public LeaveBalanceResponse getLeaveBalance(Long traineeId, Integer year, String currentUsername) {
        AppUser current = users.findByUsername(currentUsername)
                .orElseThrow(() -> new AccessDeniedException("Benutzer existiert nicht mehr"));

        if (current.getRole() == Role.TRAINEE && !current.getId().equals(traineeId)) {
            throw new AccessDeniedException("Nur der eigene Resturlaub darf angezeigt werden");
        }

        AppUser trainee = users.findById(traineeId)
                .filter(u -> u.getRole() == Role.TRAINEE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Auszubildender mit ID " + traineeId + " nicht gefunden"));

        int y = (year != null) ? year : LocalDate.now().getYear();
        return balanceService.calculate(trainee, y);
    }
}