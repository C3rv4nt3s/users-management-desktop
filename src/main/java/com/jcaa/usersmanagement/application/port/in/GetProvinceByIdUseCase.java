package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface GetProvinceByIdUseCase {
  ProvinceModel execute(@NotNull @Valid GetProvinceByIdQuery query);
}
