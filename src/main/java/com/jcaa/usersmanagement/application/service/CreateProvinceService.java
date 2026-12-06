package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.CreateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveProvincePort;
import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.application.service.mapper.ProvinceApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.ProvinceAlreadyExistsException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class CreateProvinceService implements CreateProvinceUseCase {

  private final SaveProvincePort saveProvincePort;
  private final GetProvinceByIdPort getProvinceByIdPort;
  private final Validator validator;

  @Override
  public ProvinceModel execute(final CreateProvinceCommand command) {
    validateCommand(command);

    final ProvinceId provinceId = new ProvinceId(command.id());
    ensureIdIsNotTaken(provinceId);

    final ProvinceModel provinceToSave = ProvinceApplicationMapper.fromCreateCommandToModel(command);
    return saveProvincePort.save(provinceToSave);
  }

  private void validateCommand(final CreateProvinceCommand command) {
    final Set<ConstraintViolation<CreateProvinceCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private void ensureIdIsNotTaken(final ProvinceId provinceId) {
    getProvinceByIdPort
        .getById(provinceId)
        .ifPresent(
            ignored -> {
              throw ProvinceAlreadyExistsException.becauseIdAlreadyExists(provinceId.value());
            });
  }
}
