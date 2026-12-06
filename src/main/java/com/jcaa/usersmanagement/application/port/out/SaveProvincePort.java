package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;

public interface SaveProvincePort {
  ProvinceModel save(ProvinceModel province);
}
