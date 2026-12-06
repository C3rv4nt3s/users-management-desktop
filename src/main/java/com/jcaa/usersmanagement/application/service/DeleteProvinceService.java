package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.DeleteProvinceUseCase;
import com.jcaa.usersmanagement.application.port.out.DeleteProvincePort;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import com.jcaa.usersmanagement.application.service.mapper.ProvinceApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class DeleteProvinceService implements DeleteProvinceUseCase {

  private final DeleteProvincePort deleteProvincePort;
  private final GetProvinceByIdPort getProvinceByIdPort;
  private final Validator validator;

  @Override
  public void execute(final DeleteProvinceCommand command) {
    validateCommand(command);

    final ProvinceId provinceId = ProvinceApplicationMapper.fromDeleteCommandToProvinceId(command);
    ensureProvinceExists(provinceId);
    deleteProvincePort.delete(provinceId);
  }

  private void validateCommand(final DeleteProvinceCommand command) {
    final Set<ConstraintViolation<DeleteProvinceCommand>> violations = validator.validate(command);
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
