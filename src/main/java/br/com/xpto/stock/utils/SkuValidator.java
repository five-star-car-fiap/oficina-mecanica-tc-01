package br.com.xpto.stock.utils;

import java.util.regex.Pattern;

public final class SkuValidator {
  private static final Pattern SKU_PATTERN =
      Pattern.compile("^[A-Z0-9]+(?:-[A-Z0-9]+)*-(?:PART|SUPPLY)$");

  private SkuValidator() {}

  public static String validate(String sku) {
    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException("SKU is required");
    }

    String normalized = sku.trim();

    if (normalized.length() < 5 || normalized.length() > 40) {
      throw new IllegalArgumentException("SKU must be between 5 and 40 characters");
    }

    if (!SKU_PATTERN.matcher(normalized).matches()) {
      throw new IllegalArgumentException(
          "SKU must follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern");
    }

    return normalized;
  }
}
