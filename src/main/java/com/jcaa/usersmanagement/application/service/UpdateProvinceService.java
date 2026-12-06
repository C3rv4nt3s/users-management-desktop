package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.UpdateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.port.out.UpdateProvincePort;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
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
public final class UpdateProvinceService implements UpdateProvinceUseCase {

  private final UpdateProvincePort updateProvincePort;
  private final GetProvinceByIdPort getProvinceByIdPort;
  private final Validator validator;

  @Override
  public ProvinceModel execute(final UpdateProvinceCommand command) {
    validateCommand(command);

    final ProvinceId provinceId = new ProvinceId(command.id());
    ensureProvinceExists(provinceId);

    final ProvinceModel provinceToUpdate = ProvinceApplicationMapper.fromUpdateCommandToModel(command);
    return updateProvincePort.update(provinceToUpdate);
  }

  private void validateCommand(final UpdateProvinceCommand command) {
    final Set<ConstraintViolation<UpdateProvinceCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private void ensureProvinceExists(final ProvinceId provinceId) {
    getProvinceByIdPort
        .getById(provinceId)
        .orElseThrow(() -> ProvinceNotFoundException.becauseIdWasNotFound(provinceId.value()));
  }
}
