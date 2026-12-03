package com.construction.constant;

import com.construction.utils.MessageUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

// @formatter:off

@AllArgsConstructor
@Getter
@Slf4j
public enum ExportFileNameEnum {
  CONSENT_LETTER_STATUS_EXPORT("Bao_cao_trang_thai_consent", "Báo cáo trạng thái consent", "/template-exports/ConsentLetterStatusReport.xlsx"),
  CONSENT_STATUS_EXPORT("Bao_cao_trang_thai_consent", "Báo cáo trạng thái consent", "/template-exports/ConsentStatusReport.xlsx"),
  CONSENT_LETTER_REPORT_BY_CHANNEL("Bao_cao_nghiep_vu_consent", "Báo cáo nghiệp vụ consent", "/template-exports/ConsentLetterReportByChanel.xlsx"),
  CONSENT_REPORT_BY_CHANNEL("Bao_cao_nghiep_vu_consent", "Báo cáo nghiệp vụ consent", "/template-exports/ConsentReportByChanel.xlsx"),
  CONSENT_RISK_REPORT("Bao_cao_rui_ro_consent", "Báo cáo rủi ro consent", "/template-exports/ConsentRiskReport.xlsx"),
  CONSENT_PURPOSE_EXPORT("Bao_cao_muc_dich_consent", "Bao cao muc dich consent", "/template-exports/ConsentPurposeReport.xlsx"),
  CONSENT_HISTORY_EXPORT("Bao_cao_lich_su_consent", "Báo cáo lịch sử consent", "/template-exports/ConsentHistoryReport.xlsx"),
  USER_CONSENT_EXPORT("Bao_cao_consent_nguoi_dung", "USER CONSENT", "/template-exports/UserConsentReport.xlsx"),
  CONSENT_LETTER_HISTORY_EXPORT("Bao_cao_lich_su_consent", "Báo cáo lịch sử consent", "/template-exports/ConsentLetterHistoryReport.xlsx"),
  MIG_BATCH_DETAIL("Bao_cao_chi_tiet_lo_migrate", "Báo cáo chi tiết migrate dữ liệu", "/template-exports/MigBatchDetailReport.xlsx"),
  OTHER("", "Export", "");

  private final String code;
  private final String name;
  private final String path;

  public static ExportFileNameEnum fromCode(String code) {
    for (ExportFileNameEnum exportFile : ExportFileNameEnum.values()) {
      if (exportFile.getCode().equals(code)) {
        return exportFile;
      }
    }

    log.info("Unknown export file: {}, mapping default to OTHER", code);
    return OTHER;
  }

  public String getLocalizedName() {
    String code = this.code.toLowerCase();
    if (StringUtils.isBlank(code)) {
      return null;
    }

    String key = "export.file." + code;
    return MessageUtils.getMessage(key);
  }

}
