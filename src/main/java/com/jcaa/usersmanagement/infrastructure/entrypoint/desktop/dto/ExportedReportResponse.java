package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

public record ExportedReportResponse(
    int queryNumber,
    String title,
    String format,
    int recordCount,
    String filePath,
    String generatedAt) {}
