package com.construction.constant.status;

import java.util.List;

@SuppressWarnings("all")
public class BaseStatus {
    public static final String NEWR = "NEWR"; //Tạo mới (new record)
    public static final String DRFT = "DRFT"; //Lưu nháp (new record)
    public static final String ACTV = "ACTV"; //Hoạt động (active)
    public static final String FRZU = "FRZU"; //Tạm ngưng,đóng băng (freeze up)
    public static final String DLTD = "DLTD"; //Đã huỷ (deleted)
    public static final String CNCL = "CNCL"; //Huỷ (cancel)
    public static final String LOCK = "LOCK"; //Khoá (lock)
    public static final String SECP = "SECP"; //Chờ kích hoạt (pending)
    public static final String PTCP = "PTCP"; //Chờ hoàn thành (pending to complete)
    public static final String PTSM = "PTSM"; //Đã hoàn tất thông tin, đang chờ thao tác submit (pending to submit)
    public static final String SMTM = "SMTM"; //Timeout (submit timeout)
    public static final String SUCC = "SUCC"; //Thành công (dành cho tính năng campaign)

    // Consent status
    public static final String PEND = "PEND"; //Chờ duyệt
    public static final String RJCT = "RJCT"; //Từ chối
    public static final String APPR = "APPR"; //Đã đồng ý consent
    public static final String EXPD = "EXPD"; //Hết hạn (expired)
    public static final String EXPIRING_SOON = "EXPR"; //Sắp hết hạn (Expiring soon)
    public static final String RE_CONSENT = "RECONSENT"; //Cần thu thập lại

    // Consent status TT64
    public static final String AWAITTING_AUTH       = "AWAITTING_AUTH"; //Consent chờ phê duyệt bởi người dùng
    public static final String AUTHORISED           = "AUTHORISED"; //Consent đã phê duyệt bởi người dùng
    public static final String REJECTED             = "REJECTED"; //Consent bị từ chối từ NH
    public static final String CANCEL               = "CANCEL"; //Consent bị từ chối bởi người dùng
    public static final String REVOKE               = "REVOKE"; //Consent bị thu hồi

    // Consent core payment status
    public static final String PROCESSING           = "PROCESSING"; // Đang trong quá trình thực hiện thanh toán
    public static final String COMPLETED            = "COMPLETED"; // Thanh toán thành công
    public static final String FAILED               = "FAILED"; // Thanh toán thất bại

    public static final List<String> LIST_CONSENT_STATUS = List.of(AWAITTING_AUTH, AUTHORISED, CANCEL, REVOKE, PTSM, EXPD);
    public static final List<String> LIST_CONSENT_STATUS_ALLOW_CREATE = List.of(AWAITTING_AUTH, AUTHORISED, EXPIRING_SOON);
    public static final List<String> LIST_CONSENT_STATUS_ALLOW_REVOKE = List.of(AUTHORISED, EXPIRING_SOON);
    public static final List<String> LIST_CORE_STATUS = List.of(PROCESSING, COMPLETED, FAILED);
    public static final List<String> LIST_CORE_STATUS_FINSHED = List.of(COMPLETED, FAILED);

    // Workflow status
    public static final String CKNG = "CKNG"; //Chờ kiểm tra - đang chờ duyệt (checking)
    public static final String CKPS = "CKPS"; //Chờ xử lý duyệt (Checking pending to submit)
    public static final String PSSD = "PSSD"; //Đã xử lý - đã duyệt (processed)
    public static final String CKPP = "CKPP"; //Duyệt một phần (Checking Partially approved)
    public static final String PKRJ = "PKRJ"; //Từ chối (rejected)

    // Config version
    public static final String RDGL = "RDGL"; //Sẳn sàng golive (Ready golive)

    public static final List<String> CAMPAIGN_ALLOWED_STATUSES = List.of(ACTV, RDGL);
}
