package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.util.Map;

/** Puerto de salida: ejecuta una consulta del Censo contra la base de datos (local o remota). */
public interface RunCensusQueryPort {
  QueryResultModel run(CensusQuery query, Map<String, String> filters);
}
