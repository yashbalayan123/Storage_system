package com.drivemini.dto;

public record FolderResponse(
        String id,
        String name,
        String parentId,
        String createdAt
) {}
