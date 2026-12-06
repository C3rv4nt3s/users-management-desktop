package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper;

import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateProvinceRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ProvinceResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateProvinceRequest;

import java.util.List;

public final class ProvinceDesktopMapper {

  private ProvinceDesktopMapper() {}

  public static CreateProvinceCommand toCreateCommand(final CreateProvinceRequest request) {
    return new CreateProvinceCommand(request.id(), request.name());
  }

  public static UpdateProvinceCommand toUpdateCommand(final UpdateProvinceRequest request) {
    return new UpdateProvinceCommand(request.id(), request.name());
  }

  public static DeleteProvinceCommand toDeleteCommand(final String id) {
    return new DeleteProvinceCommand(id);
  }

  public static GetProvinceByIdQuery toGetByIdQuery(final String id) {
    return new GetProvinceByIdQuery(id);
  }

  public static ProvinceResponse toResponse(final ProvinceModel province) {
    return new ProvinceResponse(province.getId().value(), province.getName().value());
  }

  public static List<ProvinceResponse> toResponseList(final List<ProvinceModel> provinces) {
    return provinces.stream().map(ProvinceDesktopMapper::toResponse).toList();
  }
}
