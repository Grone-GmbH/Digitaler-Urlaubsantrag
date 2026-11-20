package de.grone.urlaubsAntrag.service;

import de.grone.urlaubsAntrag.dto.CreateLeaveRequest;
import de.grone.urlaubsAntrag.dto.LeaveBalanceResponse;
import de.grone.urlaubsAntrag.dto.LeaveRequestResponse;
import de.grone.urlaubsAntrag.exception.BadRequestException;
import de.grone.urlaubsAntrag.exception.ConflictException;
import de.grone.urlaubsAntrag.exception.ResourceNotFoundException;
import de.grone.urlaubsAntrag.model.AppUser;
import de.grone.urlaubsAntrag.model.LeaveRequest;
import de.grone.urlaubsAntrag.model.LeaveStatus;
import de.grone.urlaubsAntrag.model.Role;
import de.grone.urlaubsAntrag.repository.AppUserRepository;
import de.grone.urlaubsAntrag.repository.LeaveRequestRepository;
import de.grone.urlaubsAntrag.util.WorkingDays;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LeaveRequestService {

    private final AppUserRepository users;
    private final LeaveRequestRepository requests;
    private final LeaveBalanceService balanceService;

    public LeaveRequestService(AppUserRepository users, LeaveRequestRepository requests,
                               LeaveBalanceService balanceService) {
        this.users = users;
        this.requests = requests;
        this.balanceService = balanceService;
    }

    /** Azubis sehen nur ihre eigenen Anträge, Ausbilder und Administratoren alle. */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> list(String username, LeaveStatus status) {
        AppUser current = loadUser(username);
        List<LeaveRequest> result = (current.getRole() == Role.TRAINEE)
                ? requests.findByTraineeOrderByCreatedAtDesc(current)
                : requests.findAllByOrderByCreatedAtDesc();
        return result.stream()
                .filter(r -> status == null || r.getStatus() == status)
                .map(LeaveRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaveRequestResponse get(Long id, String username) {
        AppUser current = loadUser(username);
        LeaveRequest request = findRequest(id);
        if (current.getRole() == Role.TRAINEE && !request.getTrainee().getId().equals(current.getId())) {
            throw new AccessDeniedException("Nur eigene Anträge dürfen angezeigt werden");
        }
        return LeaveRequestResponse.from(request);
    }

    public LeaveRequestResponse create(String username, CreateLeaveRequest dto) {
        AppUser trainee = loadUser(username);
        LocalDate start = dto.startDate();
        LocalDate end = dto.endDate();

        if (end.isBefore(start)) {
            throw new BadRequestException("Das Enddatum darf nicht vor dem Startdatum liegen");
        }
        if (start.getYear() != end.getYear()) {
            throw new BadRequestException("Ein Antrag darf nicht über den Jahreswechsel gehen - bitte zwei Anträge stellen");
        }
        int days = WorkingDays.count(start, end);
        if (days == 0) {
            throw new BadRequestException("Der gewählte Zeitraum enthält keinen Arbeitstag");
        }
        if (requests.countOverlapping(trainee, List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED), start, end) > 0) {
            throw new ConflictException("Im gewählten Zeitraum existiert bereits ein Urlaubsantrag");
        }
        LeaveBalanceResponse balance = balanceService.calculate(trainee, start.getYear());
        if (days > balance.remainingDays()) {
            throw new ConflictException("Nicht genug Resturlaub: beantragt " + days
                    + " Tage, verfügbar " + balance.remainingDays() + " Tage");
        }

        LeaveRequest request = new LeaveRequest();
        request.setTrainee(trainee);
        request.setStartDate(start);
        request.setEndDate(end);
        request.setDays(days);
        request.setStatus(LeaveStatus.PENDING);
        return LeaveRequestResponse.from(requests.save(request));
    }

    public LeaveRequestResponse approve(Long id, String username, String reason) {
        return decide(id, username, LeaveStatus.APPROVED, reason);
    }

    public LeaveRequestResponse reject(Long id, String username, String reason) {
        return decide(id, username, LeaveStatus.REJECTED, reason);
    }

    /** Azubi zieht einen noch nicht bearbeiteten eigenen Antrag zurück. */
    public LeaveRequestResponse withdraw(Long id, String username) {
        AppUser current = loadUser(username);
        LeaveRequest request = findRequest(id);
        if (!request.getTrainee().getId().equals(current.getId())) {
            throw new AccessDeniedException("Nur eigene Anträge dürfen zurückgezogen werden");
        }
        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new ConflictException("Nur unbearbeitete Anträge können zurückgezogen werden (Status: "
                    + request.getStatus() + ")");
        }
        request.setStatus(LeaveStatus.WITHDRAWN);
        return LeaveRequestResponse.from(requests.save(request));
    }

    private LeaveRequestResponse decide(Long id, String username, LeaveStatus newStatus, String reason) {
        AppUser trainer = loadUser(username);
        LeaveRequest request = findRequest(id);
        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new ConflictException("Der Antrag wurde bereits bearbeitet (Status: " + request.getStatus() + ")");
        }
        request.setStatus(newStatus);
        request.setDecisionReason(reason);
        request.setDecidedBy(trainer);
        request.setDecidedAt(LocalDateTime.now());
        return LeaveRequestResponse.from(requests.save(request));
    }

    private AppUser loadUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("Benutzer existiert nicht mehr"));
    }

    private LeaveRequest findRequest(Long id) {
        return requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Urlaubsantrag mit ID " + id + " nicht gefunden"));
    }
}
