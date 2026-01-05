package hu.mik.pte.prog5.taskmanager.dto.assignment;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private Boolean archived;
    private Long createdById;
    private String createdByName;
}
