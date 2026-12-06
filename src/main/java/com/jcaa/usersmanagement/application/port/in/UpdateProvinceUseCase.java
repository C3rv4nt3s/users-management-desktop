package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface UpdateProvinceUseCase {
  ProvinceModel execute(@NotNull @Valid UpdateProvinceCommand command);
}
