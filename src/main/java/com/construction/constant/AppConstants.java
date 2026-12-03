package com.construction.constant;

import com.construction.config.properties.DateFormatProperties;
import com.construction.service.systemparam.SystemParamService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class AppConstants {
    private final SystemParamService systemParamService;
    private final DateFormatProperties dateFormatProperties;


    private static String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static String DATE_FORMAT = "dd/MM/yyyy";
    public static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @PostConstruct
    void initBean() {
        DATE_TIME_FORMAT = dateFormatProperties.getFormatDateTime();
        DATE_FORMAT = dateFormatProperties.getFormatDate();
        BATCH_SIZE = systemParamService.getBatchSize();
    }

    public static final String DEV_PROFILE = "dev";

    public static final Map<String, String> DB_TYPE_BY_PRODUCT_NAME = Map.of(
            "PostgreSQL", "postgre",
            "Oracle", "oracle"
    );

    public static int BATCH_SIZE = 5;

    public static String getDateTimeFormat() {
        return DATE_TIME_FORMAT;
    }

    public static String getDateFormat() {
        return DATE_FORMAT;
    }

    public static final String HEAD_OFFICE_BRANCH_CODE = "010";

    public static final String TRACE_ID = "trace_id";
    public static final String REQUEST_ID = "request_id";
    public static final String USER_NAME = "user_name";

    public static final String SYS_PARAM_PATTERN_PASSWORD = "pattern_password";
    public static final String KEY_PATTERN_USERNAME = "pattern_username";
    public static final Integer MAX_ROLE_COUNT = 1;
    public static final Integer MAX_PROVIDER_COUNT = 1;
    public static final String PATTERN_YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    public static final Pattern SQL_IDENTIFIER_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]{0,62}$");

    public static final String TYPE_WORKFLOW = "WF";
    public static final String WF_FLAG = "workflow";
    public static final String EFFECT_TYPE_PERIOD = "period";
    public static final String WORKFLOW_REMARKS = "workflow.remarks";

    // START: channel
    public static final String MOBILE_CHANNEL = "mobile";
    public static final String WEB_CHANNEL = "web";
    public static final String SYS_STATUS = "status";

    // END: channel
    // START ROLE_TYPE
    public static final String ROLE_TYPE_ADMIN = "ADMIN";
    public static final String ROLE_TYPE_TELLER = "TELLER";
    public static final String ROLE_TYPE_KSV = "KSV";
    public static final int DEFAULT_SIZE_ROLE = 0;
    // END ROLE_TYPE
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String SYS_PARAM_ACTIVE_STATUS = "ACTV";
    public static final String SYS_PARAM_DELETE_STATUS = "DLTD";
    public static final int CAPTCHA_LENGTH = 6;
    public static final int MAX_LENGTH_PW = 30;

    public static final String BYTES = "Bytes";

    public static final String MIME_TYPE_EXCEL_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MIME_TYPE_EXCEL_XLS = "application/vnd.ms-excel";
    public static final String MIME_TYPE_WORD_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    public static final String MIME_TYPE_WORD_DOC = "application/msword";
    public static final String MIME_TYPE_CSV = "text/csv";

    public static final String KEY_TIME_UNIT = "time_unit";
    public static final String KEY_EFFECT_UNIT = "effect_unit";
    public static final String KEY_TRANSLATION_CONFIG = "translation_config";
    public static final String KEY_ACCEPTED_LANGUAGES = "accepted_languages";
    public static final String KEY_MAX_FILE_SIZE = "max_file_size";

    //  START: Field session
    public static final String SESSION_USER_CONTEXT = "userContext";

    public static final String USER = "USER";
    public static final String CREATE_ACTION = "CREATE";
    public static final String UPDATE_ACTION = "UPDATE";
    public static final String BLOCK_ACTION = "LOCKED";
    public static final String RESTORE_ACTION = "RESTORE";
    public static final String RESET_PASSWORD_ACTION = "RESET_PASSWORD";
    public static final String DELETE_ACTION = "DELETE";

    public static final String YES_FLAG = "Y";
    public static final String NO_FLAG = "N";
    public static final String OPER_OK = "ok";

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_EXPORT_QUERY_RANGE_IN_MONTHS  = 1;
    public static final int DEFAULT_MAX_QUERY_RANGE_IN_MONTHS = 3;
    public static final int MAX_CONSENT_HISTORY_QUERY_RANGE_MONTHS = 6;
    public static final DateTimeFormatter SEARCH_DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public static final String BRANCH_TYPE_HEAD_OFFICE = "HO";
    // START: DATE FORMAT
    public static final String DATE_FORMAT_DD_MM_YYYY_TIME = "dd/MM/yyyy HH:mm:ss";
    // END: DATE FORMAT
    public static final String MD5 = "MD5";
    // START: Locale
    public static final String VI_LOCALE = "vi_VN";
    public static final String EN_LOCALE = "en_US";
    public static final String VI_LOCALE_OCR = "vi";
    public static final String EN_LOCALE_OCR = "en";
    public static final String DEFAULT_LOCALE = VI_LOCALE;
    public static final String KEY_VALUE = "value";
    public static final String KEY_NAME_EN = "name_en";
    public static final String KEY_START_DATE_AND_END_DATE = "fromDateAndToDate";

    // START: Combobox
    public static final String USER_TYPE_COMBOBOX = "USER_TYPE";
    public static final String USER_STATUS_COMBOBOX = "USER_STATUS";
    public static final String USER_DEPARTMENT_COMBOBOX = "USER_DEPARTMENT";
    // END: Locale
    public static final String KEY_CHECK_BLANK_PASSWORD = "user.resource.password";
    public static final String KEY_CHECK_BLANK_CONFIRM_PASSWORD = "user.resource.confirmPassword";
    public static final String KEY_INVALID_ROLES = "role.resource.userTypeCode";
    public static final String KEY_CHECK_DEPARTMENT = "user.resource.department";

    public static final String FILE_LOG_CTX = "FILE_LOG_CTX";
    public static final String LOG_FILE_IDS = "_LOG_FILE_IDS_";
    public static final int MAX_ITEM_LIST = 1000;

    // END: Combobox
    public static final Long USER_ID_SYSTEM = -1L;
    public static final String USERNAME_SYSTEM = "SYSTEM";

    //  START: Auth method
    public static final String AUTH_METHOD_SMS = "SMS";
    public static final String AUTH_METHOD_SMART_OTP = "SOTP";

    // START: JOB
    public static final String CRON_BRANCH_JOB = "CRON_BRANCH_JOB";
    public static final String CRON_CARD_JOB = "CRON_CARD_JOB";
    // END: JOB

    // START: SYSTEM PARAM
    public static final String SYS_PARAM_NUMBER_VALID = "NUMBER";
    public static final String SYS_PARAM_TEXT_VALID = "TEXT";
    public static final String SYS_PARAM_OAUTH_PROVIDER_TYPE = "oauth_provider_type";
    // END: SYSTEM PARAM

    // START: OAUTH PROVIDER
    public static final String REGISTRATION_ID = "registrationId";
    public static final String REGISTRATION_ID_AZURE = "azure";
    public static final String KEY_SSO_EXPIRE_TOKEN = "oAExpireToken";
    // END: OAUTH PROVIDER

    // Search engine
    public static final String TABLE_CONFIG_LOG_SEARCH_ENGINE_KEY = "search_log_table_config";
    // Search engine

    //  START: OTHER
    public static final String ALGORITHM_AES = "AES";
    public static final String GLOBAL_MODULE_CODE = "global";
    //  END: OTHER

    // START: REGEX
    public static final String REGEX_MOBILE_VALID = "^(\\+?[0-9]{7,19})$";
    public static final String REGEX_URI_VALID = "^(https?://)([\\w.-]+)(:\\d+)?(/[\\w./-]*)?(\\?[\\w=&%-]*)?(#[\\w-]*)?$";
    //END

    //  START: MODE
    public static final String MODE_ON = "ON";
    public static final String MODE_OFF = "OFF";
    //  END
}
