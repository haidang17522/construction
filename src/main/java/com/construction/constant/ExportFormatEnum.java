package com.construction.constant;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

// @formatter:off

@Getter
@Slf4j
public enum ExportFormatEnum {
  XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
  PDF("pdf", "application/pdf");

  private final String extension;
  private final String contentType;

  ExportFormatEnum(String extension, String contentType) {
    this.extension = extension;
    this.contentType = contentType;
  }

  /**
   * Parse format từ string (case-insensitive).
   *
   * @param format string format ("xlsx", "pdf", "XLSX", "PDF")
   * @return ExportFormat enum
   * @throws IllegalArgumentException nếu format không hợp lệ
   */
  public static ExportFormatEnum fromString(String format) {
    if (format == null) {
      throw new IllegalArgumentException("Export format cannot be null");
    }
    try {
      return valueOf(format.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Unsupported export format: " + format + ". Supported formats: XLSX, PDF");
    }
  }

}
