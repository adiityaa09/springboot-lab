package edu.sst.volunteershifthub.validation;

import jakarta.validation.*;

public class TrimmedTextValidator implements ConstraintValidator<TrimmedText, String> {
  private int min, max;

  public void initialize(TrimmedText rule) {
    min = rule.min();
    max = rule.max();
  }

  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) return true;
    String trimmed = value.trim();
    return !trimmed.isBlank() && trimmed.length() >= min && trimmed.length() <= max;
  }
}
