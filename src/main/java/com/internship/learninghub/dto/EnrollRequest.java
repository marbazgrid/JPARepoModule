package com.internship.learninghub.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollRequest {
    @NotNull private Long studentId;
    @NotNull private Long courseId;
}
