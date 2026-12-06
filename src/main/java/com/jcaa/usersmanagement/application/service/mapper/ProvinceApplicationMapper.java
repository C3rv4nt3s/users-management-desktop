package com.jcaa.usersmanagement.application.service.mapper;

import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProvinceApplicationMapper {

  public ProvinceModel fromCreateCommandToModel(final CreateProvinceCommand command) {
    return ProvinceModel.create(new ProvinceId(command.id()), new ProvinceName(command.name()));
  }

  public ProvinceModel fromUpdateCommandToModel(final UpdateProvinceCommand command) {
    return ProvinceModel.create(new ProvinceId(command.id()), new ProvinceName(command.name()));
  }

  public ProvinceId fromGetProvinceByIdQueryToProvinceId(final GetProvinceByIdQuery query) {
    return new ProvinceId(query.id());
  }

  public ProvinceId fromDeleteCommandToProvinceId(final DeleteProvinceCommand command) {
    return new ProvinceId(command.id());
  }
}
