package com.drivemini.dto;

public record FileResponse(
        String id,
        String name,
        Long size,
        String contentType,
        String folderId,
        String createdAt,
        String updatedAt
) {}
