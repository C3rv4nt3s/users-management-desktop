package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetProvinceByIdUseCase;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
import com.jcaa.usersmanagement.application.service.mapper.ProvinceApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class GetProvinceByIdService implements GetProvinceByIdUseCase {

  private final GetProvinceByIdPort getProvinceByIdPort;
  private final Validator validator;

  @Override
  public ProvinceModel execute(final GetProvinceByIdQuery query) {
    validateQuery(query);

    final ProvinceId provinceId = ProvinceApplicationMapper.fromGetProvinceByIdQueryToProvinceId(query);
    return getProvinceByIdPort
        .getById(provinceId)
        .orElseThrow(() -> ProvinceNotFoundException.becauseIdWasNotFound(provinceId.value()));
  }

  private void validateQuery(final GetProvinceByIdQuery query) {
    final Set<ConstraintViolation<GetProvinceByIdQuery>> violations = validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
