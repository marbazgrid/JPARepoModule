package com.internship.learninghub.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateCourseRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull @DecimalMin("0.00")
    private BigDecimal price;

    private Long categoryId;

    @NotNull
    private Long instructorId;

    private List<LessonRequest> lessons;

    @Data
    public static class LessonRequest {
        @NotBlank  private String title;
        @Min(1)    private int durationMinutes;
        @Min(1)    private int orderIndex;
    }
}
