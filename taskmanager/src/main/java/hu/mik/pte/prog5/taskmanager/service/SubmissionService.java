package hu.mik.pte.prog5.taskmanager.service;

import hu.mik.pte.prog5.taskmanager.dto.submission.GradeDTO;
import hu.mik.pte.prog5.taskmanager.dto.submission.SubmitDTO;
import hu.mik.pte.prog5.taskmanager.dto.submission.SubmissionDTO;
import hu.mik.pte.prog5.taskmanager.entity.AppUser;
import hu.mik.pte.prog5.taskmanager.entity.Assignment;
import hu.mik.pte.prog5.taskmanager.entity.Role;
import hu.mik.pte.prog5.taskmanager.entity.Submission;
import hu.mik.pte.prog5.taskmanager.entity.SubmissionStatus;
import hu.mik.pte.prog5.taskmanager.exception.BadRequestException;
import hu.mik.pte.prog5.taskmanager.exception.ForbiddenException;
import hu.mik.pte.prog5.taskmanager.exception.NotFoundException;
import hu.mik.pte.prog5.taskmanager.repository.AssignmentRepository;
import hu.mik.pte.prog5.taskmanager.repository.SubmissionRepository;
import hu.mik.pte.prog5.taskmanager.repository.UserRepository;
import hu.mik.pte.prog5.taskmanager.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public SubmissionDTO submit(Long assignmentId, SubmitDTO dto, AppUserDetails current) {
        if (current.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can submit.");
        }

        if ((dto.getTextAnswer() == null || dto.getTextAnswer().isBlank()) &&
                (dto.getFileUrl() == null || dto.getFileUrl().isBlank())) {
            throw new BadRequestException("Either textAnswer or fileUrl must be provided.");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + assignmentId));

        if (Boolean.TRUE.equals(assignment.getArchived())) {
            throw new NotFoundException("Assignment not found: " + assignmentId);
        }

        if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new ForbiddenException("Deadline has passed.");
        }

        if (submissionRepository.findByAssignment_IdAndStudent_Id(assignmentId, current.getUserId()).isPresent()) {
            throw new BadRequestException("You have already submitted for this assignment.");
        }

        AppUser student = userRepository.findById(current.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + current.getUserId()));

        Submission s = new Submission();
        s.setAssignment(assignment);
        s.setStudent(student);
        s.setSubmittedAt(LocalDateTime.now());
        s.setTextAnswer(blankToNull(dto.getTextAnswer()));
        s.setFileUrl(blankToNull(dto.getFileUrl()));
        s.setStatus(SubmissionStatus.SUBMITTED);

        return toDto(submissionRepository.save(s));
    }

    public SubmissionDTO mySubmission(Long assignmentId, AppUserDetails current) {
        if (current.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can view this endpoint.");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + assignmentId));

        if (Boolean.TRUE.equals(assignment.getArchived())) {
            throw new NotFoundException("Assignment not found: " + assignmentId);
        }

        Submission s = submissionRepository.findByAssignment_IdAndStudent_Id(assignmentId, current.getUserId())
                .orElseThrow(() -> new NotFoundException("No submission yet for this assignment."));

        return toDto(s);
    }

    public List<SubmissionDTO> listForAssignment(Long assignmentId, AppUserDetails current) {
        if (current.getRole() != Role.INSTRUCTOR) {
            throw new ForbiddenException("Only instructors can list submissions.");
        }

        Assignment a = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + assignmentId));

        if (Boolean.TRUE.equals(a.getArchived())) {
            throw new NotFoundException("Assignment not found: " + assignmentId);
        }

        if (!a.getCreatedBy().getId().equals(current.getUserId())) {
            throw new ForbiddenException("You can only view submissions for your own assignments.");
        }

        return submissionRepository.findByAssignment_Id(assignmentId).stream()
                .map(this::toDto)
                .toList();
    }

    public SubmissionDTO grade(Long submissionId, GradeDTO dto, AppUserDetails current) {
        if (current.getRole() != Role.INSTRUCTOR) {
            throw new ForbiddenException("Only instructors can grade.");
        }

        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new NotFoundException("Submission not found: " + submissionId));

        if (!s.getAssignment().getCreatedBy().getId().equals(current.getUserId())) {
            throw new ForbiddenException("You can only grade submissions for your own assignments.");
        }

        s.setScore(dto.getScore());
        s.setFeedback(blankToNull(dto.getFeedback()));
        s.setStatus(SubmissionStatus.GRADED);

        return toDto(submissionRepository.save(s));
    }

    private SubmissionDTO toDto(Submission s) {
        SubmissionDTO dto = new SubmissionDTO();
        dto.setId(s.getId());
        dto.setAssignmentId(s.getAssignment().getId());
        dto.setStudentId(s.getStudent().getId());
        dto.setStudentName(s.getStudent().getName());
        dto.setSubmittedAt(s.getSubmittedAt());
        dto.setTextAnswer(s.getTextAnswer());
        dto.setFileUrl(s.getFileUrl());
        dto.setStatus(s.getStatus());
        dto.setScore(s.getScore());
        dto.setFeedback(s.getFeedback());
        return dto;
    }

    private String blankToNull(String v) {
        if (v == null) return null;
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }
}
