package com.project.reflash.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class AIFlashCardGenerationRequestDto {
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Size(max=6000)
    String text;

    @jakarta.validation.constraints.Size(max=500)
    String prompt;

    @NotNull(message="count is required")
    @Max(10)
    @Min(value = 1, message="card count should be greater than 1")
    Integer count;
}
