package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;

public interface DeleteProvincePort {
  void delete(ProvinceId provinceId);
}
