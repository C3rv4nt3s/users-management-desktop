package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface DeleteProvinceUseCase {
  void execute(@NotNull @Valid DeleteProvinceCommand command);
}
