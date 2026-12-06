package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.valueobject.MunicipalityId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import lombok.Value;

@Value
public class ProvinceModel {

  ProvinceId id;
  ProvinceName name;

  public static ProvinceModel create(final ProvinceId id, final ProvinceName name) {
    return new ProvinceModel(id, name);
  }

  /** A municipality belongs to this province when its id starts with the province code. */
  public boolean includes(final MunicipalityId municipalityId) {
    return id.value().equals(municipalityId.provinceCode());
  }
}
