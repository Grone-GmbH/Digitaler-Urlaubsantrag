package de.grone.urlaubsAntrag.service;

import de.grone.urlaubsAntrag.dto.LeaveBalanceResponse;
import de.grone.urlaubsAntrag.model.AppUser;
import de.grone.urlaubsAntrag.model.LeaveStatus;
import de.grone.urlaubsAntrag.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class LeaveBalanceService {

    private final LeaveRequestRepository requests;

    public LeaveBalanceService(LeaveRequestRepository requests) {
        this.requests = requests;
    }

    /** Berechnet Anspruch, genehmigte und offene Tage sowie den Resturlaub für ein Kalenderjahr. */
    public LeaveBalanceResponse calculate(AppUser trainee, int year) {
        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        int approved = requests.sumDays(trainee, LeaveStatus.APPROVED, yearStart, yearEnd).intValue();
        int pending = requests.sumDays(trainee, LeaveStatus.PENDING, yearStart, yearEnd).intValue();
        int entitlement = trainee.getAnnualLeaveDays();

        // offene (noch nicht entschiedene) Anträge werden bereits vom Resturlaub abgezogen
        return new LeaveBalanceResponse(trainee.getId(), year, entitlement, approved, pending,
                entitlement - approved - pending);
    }
}
