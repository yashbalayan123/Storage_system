package com.drivemini.dto;

import jakarta.validation.constraints.NotBlank;

public record RenameRequest(
        @NotBlank String name
) {}
