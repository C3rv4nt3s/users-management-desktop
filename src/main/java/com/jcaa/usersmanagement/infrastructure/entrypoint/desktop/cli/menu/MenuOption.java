package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),
  LIST_MUNICIPALITIES(7, "List all municipalities"),
  FIND_MUNICIPALITY(8, "Find municipality by ID"),
  CREATE_MUNICIPALITY(9, "Create municipality"),
  UPDATE_MUNICIPALITY(10, "Update municipality"),
  DELETE_MUNICIPALITY(11, "Delete municipality"),
  LIST_PROVINCES(12, "List all provinces"),
  FIND_PROVINCE(13, "Find province by code"),
  CREATE_PROVINCE(14, "Create province"),
  UPDATE_PROVINCE(15, "Update province"),
  DELETE_PROVINCE(16, "Delete province"),
  CENSUS_REPORTS(17, "Census queries, exports and email notification"),
  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }
    return Optional.empty();
  }
}

