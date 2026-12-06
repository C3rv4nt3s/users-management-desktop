package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import java.util.List;

public interface GetAllProvincesPort {
  List<ProvinceModel> getAll();
}
