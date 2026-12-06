package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto;

import java.util.List;
import java.util.Map;

public record QueryResultResponse(
    int queryNumber,
    String title,
    Map<String, String> filters,
    List<String> columns,
    List<List<String>> rows,
    String executedAt) {

  public int recordCount() {
    return rows.size();
  }
}
