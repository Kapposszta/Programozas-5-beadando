package hu.mik.pte.prog5.taskmanager.dto.submission;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SubmitDTO {
    @Size(max = 10000)
    private String textAnswer;

    @Size(max = 2000)
    private String fileUrl;
}
