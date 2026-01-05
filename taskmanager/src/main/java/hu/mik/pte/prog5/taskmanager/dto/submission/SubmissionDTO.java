package hu.mik.pte.prog5.taskmanager.dto.submission;

import hu.mik.pte.prog5.taskmanager.entity.SubmissionStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SubmissionDTO {
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private LocalDateTime submittedAt;
    private String textAnswer;
    private String fileUrl;
    private SubmissionStatus status;
    private Integer score;
    private String feedback;
}
