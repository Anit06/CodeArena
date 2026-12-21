package com.codearena.controller;

import com.codearena.dto.ContestParticipantResponse;
import com.codearena.dto.ContestRequest;
import com.codearena.dto.ContestResponse;
import com.codearena.entity.User;
import com.codearena.service.ContestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/contests")
public class ContestController {
    private final ContestService contestService;

    public ContestController(ContestService contestService) {
        this.contestService = contestService;
    }

    @GetMapping
    public List<ContestResponse> list(
            @RequestParam(required = false) @Pattern(regexp = "UPCOMING|ACTIVE|COMPLETED", flags = Pattern.Flag.CASE_INSENSITIVE) String status,
            @RequestParam(required = false) @Size(max = 160) String search,
            @RequestParam(required = false) @Pattern(regexp = "START_TIME|TITLE", flags = Pattern.Flag.CASE_INSENSITIVE) String sort,
            @AuthenticationPrincipal User user) {
        return contestService.list(status, search, sort, user == null ? null : user.getId());
    }

    @GetMapping("/my")
    public List<ContestResponse> myContests(@AuthenticationPrincipal User user) {
        return contestService.myContests(user.getId());
    }

    @GetMapping("/{id}/participants")
    public List<ContestParticipantResponse> participants(@PathVariable @Min(1) long id) {
        return contestService.participants(id);
    }

    @GetMapping("/{id}")
    public ContestResponse get(@PathVariable @Min(1) long id, @AuthenticationPrincipal User user) {
        return contestService.get(id, user == null ? null : user.getId());
    }

    @PostMapping("/{id}/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ContestParticipantResponse register(@PathVariable @Min(1) long id,
                                               @AuthenticationPrincipal User user) {
        return contestService.register(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ContestResponse create(@Valid @RequestBody ContestRequest request) {
        return contestService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContestResponse update(@PathVariable @Min(1) long id, @Valid @RequestBody ContestRequest request) {
        return contestService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable @Min(1) long id) {
        contestService.delete(id);
    }

    @PostMapping("/{id}/problems/{problemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContestResponse addProblem(@PathVariable @Min(1) long id, @PathVariable @Min(1) long problemId) {
        return contestService.addProblem(id, problemId);
    }

    @DeleteMapping("/{id}/problems/{problemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContestResponse removeProblem(@PathVariable @Min(1) long id, @PathVariable @Min(1) long problemId) {
        return contestService.removeProblem(id, problemId);
    }
}
