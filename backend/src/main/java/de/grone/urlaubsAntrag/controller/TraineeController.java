package de.grone.urlaubsAntrag.controller;

import de.grone.urlaubsAntrag.dto.LeaveBalanceResponse;
import de.grone.urlaubsAntrag.dto.TraineeResponse;
import de.grone.urlaubsAntrag.service.TraineeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/trainees")
@Tag(name = "Auszubildende")
@SecurityRequirement(name = "bearerAuth")
public class TraineeController {

    private final TraineeService traineeService;

    public TraineeController(TraineeService traineeService) {
        this.traineeService = traineeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    @Operation(summary = "Alle Auszubildenden anzeigen (Ausbilder, Administrator)")
    public List<TraineeResponse> getTrainees() {
        return traineeService.findAllTrainees();
    }

    @GetMapping("/{id}/leave-balance")
    @Operation(summary = "Resturlaub eines Auszubildenden (Azubis nur der eigene)")
    public LeaveBalanceResponse getLeaveBalance(@PathVariable Long id,
                                                @RequestParam(required = false) Integer year,
                                                Principal principal) {
        return traineeService.getLeaveBalance(id, year, principal.getName());
    }
}
