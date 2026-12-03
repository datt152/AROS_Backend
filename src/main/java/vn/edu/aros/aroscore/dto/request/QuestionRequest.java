package vn.edu.aros.aroscore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import vn.edu.aros.aroscore.entity.enums.Difficulty;
import vn.edu.aros.aroscore.entity.enums.QuestionType;

import java.util.List;

@Data
public class QuestionRequest {
    @NotNull(message = "ID Môn học không được rỗng")
    private Long subjectId;

    /** Chủ đề / chương (khuyến nghị; optional cho câu hỏi cũ). */
    private Long topicId;

    @NotBlank(message = "Nội dung câu hỏi không được rỗng")
    private String content;

    private Difficulty difficulty;

    private String explanation;

    @NotNull(message = "Có ít nhất 2 đáp án")
    @Size(min = 2, message = "Có ít nhất 2 đáp án")
    private List<AnswerOptionRequest> options;

    @NotNull(message = "Loại câu hỏi không được để trống")
    private QuestionType type;
}