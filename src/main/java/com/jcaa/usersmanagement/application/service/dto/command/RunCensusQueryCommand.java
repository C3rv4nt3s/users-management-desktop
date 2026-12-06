package com.jcaa.usersmanagement.application.service.dto.command;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

/** Número de la consulta del listado del CEA y los filtros tal como los digitó el usuario. */
public record RunCensusQueryCommand(
    @NotNull(message = "queryNumber must not be null") Integer queryNumber,
    Map<String, String> filters)
{

}
