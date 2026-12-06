package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.CreateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllProvincesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetProvinceByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateProvinceUseCase;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateProvinceRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ProvinceResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateProvinceRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper.ProvinceDesktopMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class ProvinceController {

  private final CreateProvinceUseCase createProvinceUseCase;
  private final UpdateProvinceUseCase updateProvinceUseCase;
  private final DeleteProvinceUseCase deleteProvinceUseCase;
  private final GetProvinceByIdUseCase getProvinceByIdUseCase;
  private final GetAllProvincesUseCase getAllProvincesUseCase;

  public List<ProvinceResponse> listAllProvinces() {
    return ProvinceDesktopMapper.toResponseList(getAllProvincesUseCase.execute());
  }

  public ProvinceResponse findProvinceById(final String id) {
    final var province = getProvinceByIdUseCase.execute(ProvinceDesktopMapper.toGetByIdQuery(id));
    return ProvinceDesktopMapper.toResponse(province);
  }

  public ProvinceResponse createProvince(final CreateProvinceRequest request) {
    final var province = createProvinceUseCase.execute(ProvinceDesktopMapper.toCreateCommand(request));
    return ProvinceDesktopMapper.toResponse(province);
  }

  public ProvinceResponse updateProvince(final UpdateProvinceRequest request) {
    final var province = updateProvinceUseCase.execute(ProvinceDesktopMapper.toUpdateCommand(request));
    return ProvinceDesktopMapper.toResponse(province);
  }

  public void deleteProvince(final String id) {
    deleteProvinceUseCase.execute(ProvinceDesktopMapper.toDeleteCommand(id));
  }
}
