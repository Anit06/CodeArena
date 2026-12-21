package com.codearena.controller;

import com.codearena.dto.SubmissionRequest;
import com.codearena.dto.SubmissionResponse;
import com.codearena.dto.SubmissionResultResponse;
import com.codearena.dto.SubmissionSummaryResponse;
import com.codearena.entity.User;
import com.codearena.service.SubmissionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submit(@AuthenticationPrincipal User user, @Valid @RequestBody SubmissionRequest request) {
        return submissionService.submit(user, request);
    }

    @GetMapping("/my")
    public List<SubmissionSummaryResponse> mySubmissions(@AuthenticationPrincipal User user) {
        return submissionService.mySubmissions(user.getId());
    }

    @GetMapping("/problem/{problemId}")
    public List<SubmissionSummaryResponse> forProblem(@AuthenticationPrincipal User user,
                                               @PathVariable @Min(1) long problemId) {
        return submissionService.forProblem(problemId, user.getId());
    }

    @GetMapping("/{id}/result")
    public SubmissionResultResponse result(@AuthenticationPrincipal User user, @PathVariable @Min(1) long id) {
        return submissionService.result(id, user.getId());
    }

    @GetMapping("/{id}")
    public SubmissionResponse get(@AuthenticationPrincipal User user, @PathVariable @Min(1) long id) {
        return submissionService.get(id, user.getId());
    }
}
