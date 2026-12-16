package com.project.reflash.backend.dto;

import jakarta.validation.constraints.*;
public record StudentProfileEditDto(Integer id,
        @NotBlank @Size(max=50) String firstName, @NotBlank @Size(max=50) String lastName,
        String grade, String section, String roll, String academicYear, String password,
        @NotBlank @Size(max=128) String oldPassword, @Size(max=128) String newPassword) {}
