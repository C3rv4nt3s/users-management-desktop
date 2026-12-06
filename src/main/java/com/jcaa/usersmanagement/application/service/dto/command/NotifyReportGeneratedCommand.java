package com.jcaa.usersmanagement.application.service.dto.command;

import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotifyReportGeneratedCommand(
    @NotBlank(message = "recipientEmail must not be blank")
        @Email(message = "recipientEmail must be a valid email")
        String recipientEmail,
    @NotBlank(message = "recipientName must not be blank") String recipientName,
    @NotNull(message = "report must not be null") ExportedReportModel report)
{

}
