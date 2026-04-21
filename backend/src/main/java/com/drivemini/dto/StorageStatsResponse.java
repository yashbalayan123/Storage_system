package com.drivemini.dto;

public record StorageStatsResponse(
        Long usedBytes,
        Long totalFiles
) {}
