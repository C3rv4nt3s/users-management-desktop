package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import java.util.List;

public interface GetAllProvincesUseCase {
  List<ProvinceModel> execute();
}
