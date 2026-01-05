package hu.mik.pte.prog5.taskmanager.service;

import hu.mik.pte.prog5.taskmanager.dto.assignment.*;
import hu.mik.pte.prog5.taskmanager.entity.*;
import hu.mik.pte.prog5.taskmanager.exception.*;
import hu.mik.pte.prog5.taskmanager.repository.AssignmentRepository;
import hu.mik.pte.prog5.taskmanager.repository.UserRepository;
import hu.mik.pte.prog5.taskmanager.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public List<AssignmentDTO> listAssignments(AppUserDetails current) {
        List<Assignment> list = (current.getRole() == Role.INSTRUCTOR)
                ? assignmentRepository.findByArchivedFalseAndCreatedBy_Id(current.getUserId())
                : assignmentRepository.findByArchivedFalse();

        return list.stream().map(this::toDto).toList();
    }

    public AssignmentDTO loadAssignment(Long id, AppUserDetails current) {
        Assignment a = assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));

        if (Boolean.TRUE.equals(a.getArchived())) {
            throw new NotFoundException("Assignment not found: " + id);
        }

        if (current.getRole() == Role.INSTRUCTOR && !a.getCreatedBy().getId().equals(current.getUserId())) {
            throw new ForbiddenException("You can only view your own assignments.");
        }

        return toDto(a);
    }

    public AssignmentDTO create(SaveAssignmentDTO dto, AppUserDetails current) {
        if (current.getRole() != Role.INSTRUCTOR) {
            throw new ForbiddenException("Only instructors can create assignments.");
        }

        AppUser instructor = userRepository.findById(current.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + current.getUserId()));

        Assignment a = new Assignment();
        a.setTitle(dto.getTitle());
        a.setDescription(dto.getDescription());
        a.setDeadline(dto.getDeadline());
        a.setArchived(false);
        a.setCreatedBy(instructor);

        return toDto(assignmentRepository.save(a));
    }

    public AssignmentDTO update(Long id, SaveAssignmentDTO dto, AppUserDetails current) {
        if (current.getRole() != Role.INSTRUCTOR) {
            throw new ForbiddenException("Only instructors can update assignments.");
        }

        Assignment a = assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));

        if (!a.getCreatedBy().getId().equals(current.getUserId())) {
            throw new ForbiddenException("You can only modify your own assignments.");
        }
        if (Boolean.TRUE.equals(a.getArchived())) {
            throw new BadRequestException("Archived assignment cannot be modified.");
        }

        a.setTitle(dto.getTitle());
        a.setDescription(dto.getDescription());
        a.setDeadline(dto.getDeadline());

        return toDto(assignmentRepository.save(a));
    }

    public void archive(Long id, AppUserDetails current) {
        if (current.getRole() != Role.INSTRUCTOR) {
            throw new ForbiddenException("Only instructors can archive assignments.");
        }

        Assignment a = assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));

        if (!a.getCreatedBy().getId().equals(current.getUserId())) {
            throw new ForbiddenException("You can only archive your own assignments.");
        }

        a.setArchived(true);
        assignmentRepository.save(a);
    }

    private AssignmentDTO toDto(Assignment a) {
        AssignmentDTO dto = new AssignmentDTO();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setDescription(a.getDescription());
        dto.setDeadline(a.getDeadline());
        dto.setArchived(a.getArchived());
        dto.setCreatedById(a.getCreatedBy().getId());
        dto.setCreatedByName(a.getCreatedBy().getName());
        return dto;
    }
}
