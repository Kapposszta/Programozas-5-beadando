package hu.mik.pte.prog5.taskmanager.controller;

import hu.mik.pte.prog5.taskmanager.dto.submission.*;
import hu.mik.pte.prog5.taskmanager.security.AppUserDetails;
import hu.mik.pte.prog5.taskmanager.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/api/assignments/{assignmentId}/submit")
    public SubmissionDTO submit(@PathVariable Long assignmentId,
                                @Valid @RequestBody SubmitDTO dto,
                                @AuthenticationPrincipal AppUserDetails current) {
        return submissionService.submit(assignmentId, dto, current);
    }

    @GetMapping("/api/assignments/{assignmentId}/my-submission")
    public SubmissionDTO mySubmission(@PathVariable Long assignmentId,
                                      @AuthenticationPrincipal AppUserDetails current) {
        return submissionService.mySubmission(assignmentId, current);
    }

    @GetMapping("/api/assignments/{assignmentId}/submissions")
    public List<SubmissionDTO> listForAssignment(@PathVariable Long assignmentId,
                                                 @AuthenticationPrincipal AppUserDetails current) {
        return submissionService.listForAssignment(assignmentId, current);
    }

    @PutMapping("/api/submissions/{submissionId}/grade")
    public SubmissionDTO grade(@PathVariable Long submissionId,
                               @Valid @RequestBody GradeDTO dto,
                               @AuthenticationPrincipal AppUserDetails current) {
        return submissionService.grade(submissionId, dto, current);
    }

}
