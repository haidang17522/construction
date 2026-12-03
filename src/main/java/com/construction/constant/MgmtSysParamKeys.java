package com.construction.constant;

public class MgmtSysParamKeys {
    // Integration root API
    public static final String INTEGRATION_API_URL_KEY = "integration_api_url_key";
    // Get otp
    public static final String API_AUTH_GENERATE_OTP = "api_generate_otp_path";
    // Get transaction otp
    public static final String API_AUTH_GENERATE_TRANSACTION_OTP = "api_generate_transaction_otp_path";
    // Verify otp
    public static final String API_AUTH_VERIFY_OTP = "api_verify_otp_path";
    // Verify transaction otp
    public static final String API_AUTH_VERIFY_TRANSACTION_OTP = "api_verify_transaction_otp_path";
    // App key
    public static final String HEADER_LOGIN_APP_KEY = "login_app_key";
    // Get Payment Detail
    public static final String API_GET_PAYMENT_DETAIL = "api_get_core_payment_detail";
    // Get Source Account
    public static final String API_GET_SOURCE_ACCOUNT = "api_get_core_source_account";
    // Update Core Payment
    public static final String API_AUTH_UPDATE_PAYMENT_CORE = "api_update_payment_core_path";

    public static final String API_GET_CASH_IN_EWALLET_DETAIL = "api_get_core_ewallet_detail";

    public static final String MGMT_CONSENT_API_HOST_KEY = "mgmt_consent_api_host_key";

    // Apic root API
    public static final String APIC_API_URL_KEY = "apic_api_url_key";
    // Get token
    public static final String API_GET_TOKEN_PATH = "api_get_token_path";
    public static final String GET_TOKEN_APIC_REQUEST = "get_token_apic_request";
    // Get path
    public static final String API_GET_TASK_PATH = "api_get_task_path";
    public static final String API_GET_APP_DETAIL_PATH = "api_get_app_detail_path";
    public static final String API_GET_CONSUMER_DETAIL_PATH = "api_get_consumer_detail_path";
    public static final String API_GET_MEMBER_INVITATION_PATH = "api_get_member_invitation_path";
    public static final String API_GET_CONSUMER_ORG_ROLE_PATH = "api_get_consumer_org_role_path";

    // Get consumer - IAM service
    public static final String API_GET_IAM_CONSUMER_PATH = "api_get_iam_consumer_path";
    // Create consumer - IAM service
    public static final String API_CREATE_IAM_CONSUMER_PATH = "api_create_iam_consumer_path";
    // Get user detail - IAM service
    public static final String API_GET_IAM_USER_DETAIL_PATH = "api_get_iam_user_detail_path";
    // Create user - IAM service
    public static final String API_CREATE_IAM_USER_PATH = "api_create_iam_user_path";
    // Get app detail - IAM service
    public static final String API_GET_IAM_APP_DETAIL_PATH = "api_get_iam_app_detail_path";
    // Create app - IAM service
    public static final String API_CREATE_IAM_APP_PATH = "api_create_iam_app_path";
    // Create app credential - IAM service
    public static final String API_CREATE_IAM_APP_CREDENTIAL_PATH = "api_create_iam_app_credential_path";
    // Update app - IAM service
    public static final String API_UPDATE_IAM_APP_PATH = "api_update_iam_app_path";
    // Delete app - IAM service
    public static final String API_DELETE_IAM_APP_PATH = "api_delete_iam_app_path";
    // Get subscription detail - IAM service
    public static final String API_GET_IAM_APP_SUB_PATH = "api_get_iam_app_sub_path";
    // Create subscription - IAM service
    public static final String API_CREATE_IAM_SUB_PATH = "api_create_iam_sub_path";
    // Get product detail - IAM service
    public static final String API_GET_IAM_PRODUCT_DETAIL_PATH = "api_get_iam_product_detail_path";
    // Get app credentials - IAM service
    public static final String API_GET_IAM_APP_CREDENTIALS_PATH = "api_get_iam_app_credentials_path";
    // Update app credentials (client-secret) - IAM service
    public static final String API_UPDATE_IAM_APP_SEC_PATH = "api_update_iam_app_sec_path";

    // Scheduler root API
    public static final String SCHEDULER_API_URL_KEY = "scheduler_api_url_key";
    // Trigger Create Partner Job
    public static final String API_TRIGGER_CREATE_PARTNER_JOB = "api_trigger_create_partner_job";
    // Trigger Approve Partner Job
    public static final String API_TRIGGER_APPROVE_PARTNER_JOB = "api_trigger_approve_partner_job";
    // Trigger Consent Search Sync Job
    public static final String API_TRIGGER_CONSENT_SEARCH_SYNC_JOB = "api_trigger_consent_search_sync_job";
    // Cancel Consent Search Sync Job
    public static final String API_CANCEL_CONSENT_SEARCH_SYNC_JOB = "api_cancel_consent_search_sync_job";
    // Trigger Reconsent Campaign Job
    public static final String API_TRIGGER_RECONSENT_CAMPAIGN = "api_trigger_reconsent_campaign";

    public static final String MAX_SYNC_RETRY_COUNT = "max_sync_retry_count";

    public static final String NOTIFICATION_TIME = "notification_time";

    public static final String MAPPING_SCOPE = "mapping_scope";

    // Kênh mặc định khi request không mang appType
    public static final String DEFAULT_APP_TYPE = "login-my-tab";
    public static final String UPDATE_PAYMENT_CORE_CHANNEL = "update_payment_core_channel";
    public static final String CONSENT_PURPOSE_REPORT_MAX_SEARCH_DAYS = "consent_purpose_report_max_search_days";

    // Mã định danh application mặc định
    public static final String DEFAULT_APPLICATION_CLIENT_ID = "default_application_client_id";
    public static final String CONSENT_FILLER_MAX_MONTHS = "consent_filter_max_months";

    // Số lượng email tối đa được đăng ký nhận thông báo
    public static final String EMAIL_MAX_COUNT = "email_max_count";

    // Danh sách biến consent letter
    public static final String CONSENT_LETTER_VARIABLES = "consent_letter_variables";

    private MgmtSysParamKeys() {
    }
}
