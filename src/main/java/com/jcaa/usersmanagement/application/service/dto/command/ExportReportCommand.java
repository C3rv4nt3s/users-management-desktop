package com.jcaa.usersmanagement.application.service.dto.command;

import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ExportReportCommand(
    @NotNull(message = "result must not be null") QueryResultModel result,
    @NotBlank(message = "format must not be blank") String format)
{

}
