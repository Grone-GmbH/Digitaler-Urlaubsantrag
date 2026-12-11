package de.grone.urlaubsAntrag.controller;

import de.grone.urlaubsAntrag.dto.CreateLeaveRequest;
import de.grone.urlaubsAntrag.dto.DecisionRequest;
import de.grone.urlaubsAntrag.dto.LeaveRequestResponse;
import de.grone.urlaubsAntrag.dto.RejectRequest;
import de.grone.urlaubsAntrag.model.LeaveStatus;
import de.grone.urlaubsAntrag.service.LeaveRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")   // laut Projektarbeitsblatt
@Tag(name = "Urlaubsanträge")
@SecurityRequirement(name = "bearerAuth")
public class LeaveRequestController {

    private final LeaveRequestService service;

    public LeaveRequestController(LeaveRequestService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Urlaubsanträge anzeigen (Azubi: eigene, Ausbilder/Admin: alle), optional nach Status filtern")
    public List<LeaveRequestResponse> list(@RequestParam(required = false) LeaveStatus status, Principal principal) {
        return service.list(principal.getName(), status);
    }

    @PostMapping
    @PreAuthorize("hasRole('TRAINEE')")
    @Operation(summary = "Urlaubsantrag stellen (Azubi)")
    public ResponseEntity<LeaveRequestResponse> create(@Valid @RequestBody CreateLeaveRequest request,
                                                       Principal principal) {
        LeaveRequestResponse created = service.create(principal.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Einzelnen Urlaubsantrag anzeigen")
    public LeaveRequestResponse get(@PathVariable Long id, Principal principal) {
        return service.get(id, principal.getName());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('TRAINER')")
    @Operation(summary = "Antrag genehmigen (Ausbilder), Begründung optional")
    public LeaveRequestResponse approve(@PathVariable Long id,
                                        @RequestBody(required = false) @Valid DecisionRequest body,
                                        Principal principal) {
        String reason = (body == null) ? null : body.reason();
        return service.approve(id, principal.getName(), reason);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('TRAINER')")   // vorher fälschlich TRAINEE
    @Operation(summary = "Antrag ablehnen (Ausbilder), Begründung Pflicht")
    public LeaveRequestResponse reject(@PathVariable Long id,
                                       @Valid @RequestBody RejectRequest body,
                                       Principal principal) {
        return service.reject(id, principal.getName(), body.reason());
    }

    @PutMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('TRAINEE')")
    @Operation(summary = "Eigenen, noch unbearbeiteten Antrag zurückziehen (Azubi)")
    public LeaveRequestResponse withdraw(@PathVariable Long id, Principal principal) {
        return service.withdraw(id, principal.getName());
    }
}