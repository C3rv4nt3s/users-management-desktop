package com.jcaa.usersmanagement.domain.valueobject;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.exception.InvalidProvinceIdException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProvinceIdTest {

  @ParameterizedTest
  @ValueSource(strings = {"13", " 13 ", "  13  ", "13\t"})
  @DisplayName("Should create ProvinceId with trimmed value")
  void shouldCreateProvinceIdWithTrimmedValue(final String input) {
    assertEquals("13", new ProvinceId(input).toString());
  }

  @Test
  @DisplayName("Un código con cero a la izquierda es válido (ej. 08 = Barcelona)")
  void shouldAcceptLeadingZero() {
    assertEquals("08", new ProvinceId("08").value());
  }

  @Test
  @DisplayName("Dos ProvinceId con el mismo valor son iguales")
  void shouldBeEqualWhenValueIsTheSame() {
    assertEquals(new ProvinceId("13"), new ProvinceId(" 13 "));
  }

  @Test
  @DisplayName("Should throw NullPointerException when ProvinceId is null")
  void shouldThrowNullPointerExceptionWhenIdIsNull() {
    assertThrows(NullPointerException.class, () -> new ProvinceId(null));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "\t", "\n"})
  @DisplayName("Should throw InvalidProvinceIdException when the id is empty")
  void shouldThrowWhenIdIsEmpty(final String input) {
    assertThrows(InvalidProvinceIdException.class, () -> new ProvinceId(input));
  }

  @ParameterizedTest
  @ValueSource(strings = {"1", "133", "1A", "ab", "1 3", "-1", "13034"})
  @DisplayName("Should throw InvalidProvinceIdException when the id is not a 2-digit code")
  void shouldThrowWhenFormatIsInvalid(final String input) {
    assertThrows(InvalidProvinceIdException.class, () -> new ProvinceId(input));
  }
}
