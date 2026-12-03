package com.construction.constant;

import com.construction.constant.status.BaseStatus;

import java.util.List;
import java.util.Map;

public class MgmtConstants {

    public static final String VI = "vi";

    public static final int NEW_VERSION = 1;

    public static final int MAX_FILE = 10;

    public static final long FILE_SIZE = 52428800;

    public static final int BATCH_SIZE = 5;

    public static final String FILE_CONTENT_TYPE = "application/pdf";

    public static final String REGEX_HTTP_URL = "^https?://[\\w.-]+(?::\\d+)?(?:/.*)?$";

    public static final String APIC_SUBSCRIPTION_REQUEST_TYPE = "subscription";

    public static final String AIS = "AIS";

    public static final String PIS = "PIS";

    public static final String EWALLET = "EWLTS";

    public static final String EWLNK = "EWLNK";

    public static final String PIS_PURPOSE = "PIS_PURPOSE";

    public static final String PIS_RESOURCE = "PIS_RESOURCE";

    public static final String EWLTS_PURPOSE = "EWLTS_PURPOSE";

    public static final String EWLTS_RESOURCE = "EWLTS_RESOURCE";

    public static final int BATCH_SIZE_REPORT = 10000;

    public  static final Map<String, String> DEFAULT_CONFIG_PURPOSE =
            Map.of(
                    MgmtConstants.EWALLET, MgmtConstants.EWLTS_PURPOSE,
                    MgmtConstants.PIS, MgmtConstants.PIS_PURPOSE
            );

    public  static final Map<String, String> DEFAULT_CONFIG_RESOURCE =
            Map.of(
                    MgmtConstants.EWALLET, MgmtConstants.EWLTS_RESOURCE,
                    MgmtConstants.PIS, MgmtConstants.PIS_RESOURCE
            );



    public static final String UNKNOWN = "UNKNOWN";

    public static final String REASON = "reason";

    public static final String CONSENT_LETTER_CODE = "CONSENT_LETTER_CODE";

    public static final String USER_AGENT_HEADER = "User-Agent";

    public static final List<String> TYPE_DATA_SUBJECT_CUSTOMER = List.of(AIS, PIS, EWALLET);
    public static final List<String> SCOPE_TT64 = List.of(AIS, PIS, EWALLET, EWLNK);

    public static final List<String> PARTNER_STATUS = List.of(BaseStatus.ACTV, BaseStatus.DLTD);

    public static final List<String> CONTRACT_STATUS = List.of(BaseStatus.ACTV, BaseStatus.DLTD);

    public static final List<String> SUBSCRIPTION_STATUS = List.of(BaseStatus.NEWR, BaseStatus.ACTV, BaseStatus.PEND, BaseStatus.DLTD);

    public static final List<String> TASK_STATUS = List.of(BaseStatus.ACTV, BaseStatus.PTCP);

    public static final List<String> RELATION_STATUS = List.of(BaseStatus.ACTV, BaseStatus.DLTD);

    /*
     * System param status
     */
    public static final List<String> SYSTEM_PARAM_STATUS = List.of(BaseStatus.ACTV, BaseStatus.DLTD, BaseStatus.FRZU);

    public static final List<String> ALLOWED_STATUS_TO_UPDATE = List.of(BaseStatus.ACTV);

    public static final List<String> ALLOWED_STATUS_TO_INACTIVATE = List.of(BaseStatus.ACTV);

    public static final List<String> ALLOWED_STATUS_TO_DELETE = List.of(BaseStatus.ACTV, BaseStatus.FRZU);

    public static final List<String> ALLOWED_STATUS_TO_ACTIVE = List.of(BaseStatus.FRZU);

    public static final List<String> ALLOWED_CHANGE_STATUSES = List.of(BaseStatus.FRZU, BaseStatus.DLTD);

    /*
     * Application credentials
     */
    public static final List<String> APPLICATION_CREDENTIAL_STATUS = List.of(BaseStatus.ACTV, BaseStatus.DLTD);

    public static final List<String> ALLOWED_STATUS_TO_REVOKE_CONSENT = List.of(BaseStatus.AUTHORISED, BaseStatus.EXPIRING_SOON);

    public static final List<String> ALLOWED_STATUS_TO_RENEW_CONSENT = List.of(BaseStatus.AUTHORISED, BaseStatus.EXPIRING_SOON);

    public static final List<String> ALLOWED_REQUEST_STATUS_TO_UPDATE_CONSENT = List.of(BaseStatus.AUTHORISED, BaseStatus.CANCEL);
    /*
     * Workflow
     */
    public static final String PROCESS_VARIABLE_WORKFLOW_APPROVED = "workflowApproved";
    public static final String PROCESS_VARIABLE_WORKFLOW_MIGRATION_TYPE = "workflowMigrationType";
    public static final List<String> LIST_WF_PEND = List.of(BaseStatus.CKNG, BaseStatus.CKPP, BaseStatus.CKPS);

    /*
     * Consent letter
     */

    public static final List<String> ALLOWED_STATUS_TO_UPDATE_CONSENT_LETTER = List.of(BaseStatus.EXPIRING_SOON, BaseStatus.AUTHORISED);

    public static final String APIC_TASK_PEND = "pending";
    public static final String WORKFLOW_SYSTEM_CMP = "CMP";
    public static final String WORKFLOW_SYSTEM_APIC = "APIC";
    public static final String WORKFLOW_SYSTEM_KAFKA = "KAFKA";
    public static final String WORKFLOW_SYSTEM_NONE = "NONE";

    public static final String WORKFLOW_EVENT_TYPE_NONE = "NONE";
    public static final String WORKFLOW_EVENT_TYPE_REST = "REST";
    public static final String WORKFLOW_EVENT_TYPE_KAFKA = "KAFKA";


    public static final String MGMT_BACKEND_SYSTEM = "CMP_BACKEND";
    public static final String RESPONSE_CODE_SUCCESS  = "000000";
    public static final String RESPONSE_CODE_INVALID_OTP  = "CHA003";
    public static final String RESPONSE_CODE_OTP_EXPIRED  = "CHA002";

    public static final String KEY_DEFAULT  = "default";

    /*
    * Sub Module Masterdate
     */

    public static final List<String> SUB_MODULE_MASTERDATA = List.of("masterData");


    public static final Integer CONSENT_EFFECT_DAY_AIS = 180;
    public static final Integer CONSENT_TIMEOUT_VALUE_PIS = 180;
    public static final Integer CONSENT_TIMEOUT_VALUE_EWLTS = 180;

    public  static final Map<String, Integer> CONSENT_EFFECT_DAY_MAP =
            Map.of(
                    MgmtConstants.AIS, MgmtConstants.CONSENT_EFFECT_DAY_AIS,
                    MgmtConstants.PIS, MgmtConstants.CONSENT_TIMEOUT_VALUE_PIS,
                    MgmtConstants.EWALLET, MgmtConstants.CONSENT_TIMEOUT_VALUE_EWLTS
            );

    // PIS
    public static final String PIS_OTP_STATUS_CORE = "VERIFIED";
    public static final String PARTNER_NO = "partnerno";
    public static final String TPP_ID = "tppId";
    public static final String PIS_SELECTED_DEBIT_ACCT_NO = "selectedDebitAcctNo";
    public static final String PIS_PAYMENT_DETAIL = "paymentDetail";
    public static final String PIS_SOURCE_ACCOUNT_LIST = "sourceAccountList";

    // E_WALLET
    public static final String EWLTS_CASH_IN_DETAIL = "eWalletDetail";
    //Application
    public static final int MAX_SIZE_APP_REDIRECT                     = 100;
    public static final String APP_REDIRECT_APP_ID_KEY                = "appId";
    public static final String APP_REDIRECT_URL_KEY                   = "redirectUrl";
    public static final String APP_REDIRECT_STATUS_KEY                = "status";
    public static final String APP_REDIRECT_CREATED_BY_KEY            = "createdBy";
    public static final String APP_REDIRECT_UPDATED_BY_KEY            = "updatedBy";

    /*
     * Partner
     */
    public static final String PARTNER_TASK_TYPE = "consumer_onboarding";
    public static final List<String> ALLOWED_STATUS_TO_UPDATE_PARTNER = List.of(BaseStatus.ACTV);

    public static final String SYS_PARAM_TYPE_COMBOBOX = "COMBOBOX";

    public static final String NOTIFY_CONFIG_TYPE = "NOTIFY_CONFIG";

    /*
     * Notification config event keys (system param detail con cua notification_config)
     */
    public static final String NOTIFY_CONFIG_PARENT_KEY = "notification_config";
    public static final String NOTIFY_CONFIG_MESSAGE_TEMPLATE = "message_template";
    public static final String NOTIFY_CONFIG_SUPPORTED_EVENTS = "supported_events";
    public static final String NOTIFY_CONFIG_CONSENT_CATEGORY = "consent_category";

    public static final String NOTIFY_CONSENT_CATEGORY_GENERAL = "GENERAL";

    public static final String NOTIFY_EVENT_CONSENT_GRANTED = "CONSENT_GRANTED";
    public static final String NOTIFY_EVENT_CONSENT_UPDATED = "CONSENT_UPDATED";
    public static final String NOTIFY_EVENT_CONSENT_EXPIRING = "CONSENT_EXPIRING";
    public static final String NOTIFY_EVENT_CONSENT_EXPIRED = "CONSENT_EXPIRED";
    public static final String NOTIFY_EVENT_CONSENT_REVOKED = "CONSENT_REVOKED";
    public static final String NOTIFY_EVENT_RECONSENT_REQUEST = "RECONSENT_REQUEST";
    public static final String NOTIFY_EVENT_CONSENT_RISK = "CONSENT_RISK";

    public static final List<String> NOTIFY_EVENT_KEYS_AKEY = List.of(
            NOTIFY_EVENT_CONSENT_GRANTED,
            NOTIFY_EVENT_CONSENT_UPDATED,
            NOTIFY_EVENT_CONSENT_EXPIRING,
            NOTIFY_EVENT_CONSENT_EXPIRED,
            NOTIFY_EVENT_CONSENT_REVOKED,
            NOTIFY_EVENT_RECONSENT_REQUEST,
            NOTIFY_EVENT_CONSENT_RISK
    );

    public static final List<String> NOTIFY_EVENT_KEYS_VKEY = List.of(
            NOTIFY_EVENT_CONSENT_REVOKED
    );

    /*
     * Notification config JSON field names + allowed values
     */
    public static final String ONLINE = "Online";
    public static final String SEMI_ONLINE = "Semi-Online";

    /*
    * DATA SUBJECT IDENTIFIER
    * */
    public static final String SUBJECT_ID_TYPE_USERNAME =  "USER_NAME";
    public static final String SUBJECT_ID_TYPE_CLIENT_NO =  "CLIENT_NO";


    public static final String EXPIRATION_TYPE_TIMEOUT = "TIME_OUT";
    public static final String EXPIRATION_TYPE_EFFECTIVE_TO= "EFFECTIVE_TO";

    public static final String BRANCH_TYPE_HEAD_OFFICE = "HO";
    public static final String BRANCH_TYPE_BRANCH = "BR";
    public static final String CUS_TYPE = "subject_type";

    public static final String ACB_KEY_CIF_NO = "CUSTOMER CONSENT";
    public static final String VIB_KEY_CIF_NO = "Customer Consent";

    public static final String ACB_KEY_APPLICATION = "APPLICATIONS";
    public static final String VIB_KEY_APPLICATION = "Applications";

    public static final String ACB_KEY_CONSENTS = "CONSENTS";
    public static final String VIB_KEY_CONSENTS = "Consents";

    public static final String ACB_KEY_USERNAME = "FULL NAME";
    public static final String VIB_KEY_USERNAME = "Username";

    public static final String ACB_KEY_BRANCH = "BRANCH NAME";
    public static final String VIB_KEY_BRANCH = "Branch Name";

    /*
     * SEARCH ENGINE
     * */
    public static final String ALL= "ALL";

    public static final String SCHEMA_VERSION = "1.0.0";

    public static final String FIELD_USER_IDENTITY = "userIdentifier";

    public static final String FIELD = "field";

    public static final String FIELD_TRACK_TOTAL_HIT = "track_total_hits";

    public static final String FIELD_SOURCE = "_source";

    public static final String FIELD_SEARCH_AFTER = "search_after";

    public static final String FIELD_QUERY = "query";

    public static final String FIELD_FILTER = "filter";

    public static final String FIELD_TABLE_NAME = "tableName";

    public static final String FIELD_CHANNEL = "channel";

    public static final String FIELD_DATA_ID = "data.id";

    public static final String FIELD_DATA_APPLICATION_ID = "data.applicationId";

    public static final String FIELD_SHOULD = "should";

    public static final String FIELD_MINIMUM_SHOULD_MATCH = "minimum_should_match";

    public static final String FIELD_INCLUDES = "includes";

    public static final String FIELD_STATUS = "status";

    public static final String OPEN_SEARCH = "opensearch";

    /*
     * Time unit
     */
    public static final String TIME_UNIT_DAY = "day";

    public static final String EWALLET_TOKEN = "ewalletToken";
    public static final String INSTRUCTED_AMOUNT = "instructedAmount";
    public static final String VALUE = "value";
    public static final String AMOUNT = "amount";

    // File name template
    public static final String CONTRACT_ZIP = "Thong_tin_hop_dong.zip";
    /*
     * Campaign
     */

    // Using for template: Template_Import_CIF_Pilot.xlsx
    public static final String CUSTOMER_ORG_NAME_1 = "KHDN";
    public static final String CUSTOMER_IND_NAME_1 = "KHCN";
    public static final String CUSTOMER_CHILD_IND_NAME = "KH dưới 7 tuổi - Giám hộ CN";
    public static final String CUSTOMER_CHILD_ORG_NAME = "KH dưới 7 tuổi - Giám hộ DN";
    public static final String CUSTOMER_MINOR_IND_NAME = "KH đủ 7 tuổi đến dưới 16 tuổi - Giám hộ CN";
    public static final String CUSTOMER_MINOR_ORG_NAME = "KH đủ 7 tuổi đến dưới 16 tuổi - Giám hộ DN";
    public static final String CUSTOMER_RESTRICTED_IND_NAME = "KH hạn chế nhận thức - Giám hộ CN";
    public static final String CUSTOMER_RESTRICTED_ORG_NAME = "KH hạn chế nhận thức - Giám hộ DN";
    public static final String CUSTOMER_ORG_EXCEPTION_NAME = "KH doanh nghiệp ngoại lệ";
    public static final String CUSTOMER_IND_EXCEPTION_NAME = "KH cá nhân ngoại lệ";

    // Template list
    public static final String TEMPLATE_IMPORT_CIF_PILOT = "template-exports/Template_Import_CIF_Pilot.xlsx";

    // File name pattern
    public static final String RESULT_FILE_NAME_PATTERN = "{0}_Result_Export.xlsx";
    public static final String PILOT_PREFIX = "Pilot";
    public static final String GO_LIVE_PREFIX = "Golive";
	public static final int UPLOAD_ROW_LIMIT = 1000;
    public static final String LOGIN_APP_TYPE = "login_app_type";
    public static final String DEFAULT_APP_CHANNEL_KEY = "login-my-tab";
    public static final String BUSSINESS_APP_TYPE = "login-biz-tab";

    public static final String LINKED_ID = "linkedId";

    public static final String MESSAGE_TEMPLATE_KEY = "message_template";
    public static final String CONSENT_CATEGORY_KEY = "consent_category";

    /*
     * Search aggregation fields and consent trend
     */
    public static final String FIELD_AGGS = "aggs";
    public static final String FIELD_AGGREGATIONS = "aggregations";
    public static final String FIELD_SIZE = "size";
    public static final String FIELD_FILTERS = "filters";
    public static final String FIELD_TERM = "term";
    public static final String FIELD_BOOL = "bool";
    public static final String FIELD_BUCKETS = "buckets";
    public static final String FIELD_KEY_AS_STRING = "key_as_string";
    public static final String FIELD_DOC_COUNT = "doc_count";
    public static final String FIELD_STATUS_KEYWORD = "status.keyword";
    public static final String FIELD_DATA_UPDATED_AT = "data.updatedAt";
    public static final String FIELD_DATA_GRANTED_AT = "data.grantedAt";
    public static final String AGG_OPENING_COUNT = "openingCount";
    public static final String AGG_IN_PERIOD = "inPeriod";
    public static final String AGG_BY_PERIOD = "byPeriod";
    public static final String AGG_CUMULATIVE_PERIODS = "cumulativePeriods";
    public static final String AGG_CONSENT_LETTERS = "consentLetters";
    public static final String AGG_NEW_CONSENTS = "newConsents";
    public static final String PERIOD_MONTH = "MONTH";

    public static final String ADMIN_ROLE = "ADMIN";
    public static final String USER_ROLE = "USER";
    public static final List<String> LIST_ROLE = List.of(ADMIN_ROLE, USER_ROLE);

    private MgmtConstants() {
        throw new IllegalStateException("Utility class");
    }
}
