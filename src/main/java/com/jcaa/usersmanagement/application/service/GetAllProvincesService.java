package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetAllProvincesUseCase;
import com.jcaa.usersmanagement.application.port.out.GetAllProvincesPort;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetAllProvincesService implements GetAllProvincesUseCase {

  private final GetAllProvincesPort getAllProvincesPort;

  @Override
  public List<ProvinceModel> execute() {
    return getAllProvincesPort.getAll();
  }
}
