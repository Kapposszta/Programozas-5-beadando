package hu.mik.pte.prog5.taskmanager.controller;

import hu.mik.pte.prog5.taskmanager.dto.assignment.*;
import hu.mik.pte.prog5.taskmanager.security.AppUserDetails;
import hu.mik.pte.prog5.taskmanager.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping
    public List<AssignmentDTO> list(@AuthenticationPrincipal AppUserDetails current) {
        return assignmentService.listAssignments(current);
    }

    @GetMapping("/{id}")
    public AssignmentDTO load(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails current) {
        return assignmentService.loadAssignment(id, current);
    }

    @PostMapping
    public AssignmentDTO create(@Valid @RequestBody SaveAssignmentDTO dto,
                                @AuthenticationPrincipal AppUserDetails current) {
        return assignmentService.create(dto, current);
    }

    @PutMapping("/{id}")
    public AssignmentDTO update(@PathVariable Long id,
                                @Valid @RequestBody SaveAssignmentDTO dto,
                                @AuthenticationPrincipal AppUserDetails current) {
        return assignmentService.update(id, dto, current);
    }

    @DeleteMapping("/{id}")
    public void archive(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails current) {
        assignmentService.archive(id, current);
    }
}
