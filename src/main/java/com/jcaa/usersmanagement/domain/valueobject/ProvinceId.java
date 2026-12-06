package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidProvinceIdException;
import java.util.Objects;
import java.util.regex.Pattern;

public record ProvinceId(String value) {

  private static final Pattern FORMAT = Pattern.compile("\\d{2}");

  public ProvinceId {
    final String normalizedValue = Objects.requireNonNull(value, "ProvinceId cannot be null").trim();
    validateNotEmpty(normalizedValue);
    validateFormat(normalizedValue);
    value = normalizedValue;
  }

  private static void validateNotEmpty(final String normalizedValue) {
    if (normalizedValue.isEmpty()) {
      throw InvalidProvinceIdException.becauseValueIsEmpty();
    }
  }

  private static void validateFormat(final String normalizedValue) {
    if (!FORMAT.matcher(normalizedValue).matches()) {
      throw InvalidProvinceIdException.becauseFormatIsInvalid();
    }
  }

  @Override
  public String toString() {
    return value;
  }
}
