package hu.mik.pte.prog5.taskmanager.dto.submission;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GradeDTO {
    @Min(0) @Max(100)
    private Integer score;

    private String feedback;
}
