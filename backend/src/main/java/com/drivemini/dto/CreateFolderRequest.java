package com.drivemini.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateFolderRequest(
        @NotBlank String name,
        String parentId
) {}
