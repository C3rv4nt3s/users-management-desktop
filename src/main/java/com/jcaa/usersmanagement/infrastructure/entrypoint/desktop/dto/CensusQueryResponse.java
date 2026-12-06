package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

import java.util.List;

public record CensusQueryResponse(int number, String statement, List<QueryFilterResponse> filters) {}
