package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import java.util.Optional;

public interface GetProvinceByIdPort {
  Optional<ProvinceModel> getById(ProvinceId provinceId);
}
