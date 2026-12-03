package com.construction.utils;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.exception.BusinessException;
import com.construction.exception.FieldValidationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.Objects;

@Slf4j
public class DateTimeUtil {
    private static final SimpleDateFormat SDF = new SimpleDateFormat(AppConstants.DATE_FORMAT_DD_MM_YYYY_TIME);

    /**
     * Retrieves the current system date and time formatted as a String
     * using the default pattern (dd/MM/yyyy HH:mm:ss).
     *
     * @return Current date and time as a formatted String.
     */
    public static String getCurrentDateTime() {
        return getCurrentDateTime(AppConstants.DATE_FORMAT_DD_MM_YYYY_TIME);
    }

    /**
     * Retrieves the current system date and time formatted as a String
     * according to the specified pattern.
     *
     * @param pattern The desired date/time format (e.g., "yyyy-MM-dd", "HH:mm").
     * @return Current date and time as a formatted String.
     */
    public static String getCurrentDateTime(String pattern) {
        return SDF.format(new Date());
    }

    /**
     * Calculates a {@link Timestamp} representing the current moment plus a
     * specified number of milliseconds.
     * Commonly used for setting expiration times for tokens or temporary records.
     *
     * @param millis The number of milliseconds to add to the current time.
     * @return A {@link Timestamp} object for the future point in time.
     */
    public static Timestamp getTimestampPlusMilliSeconds(long millis) {
        return Timestamp.from(Instant.now().plusMillis(millis));
    }

    public static String parseString(Timestamp timestamp) {
        try {
            if (Objects.isNull(timestamp)) {
                return null;
            }
            return SDF.format(timestamp);
        } catch (Exception e) {
            return null;
        }
    }

    public static Date parseDate(String s) {
        try {
            return SDF.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDate parseLocalDate(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            return null;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern(AppConstants.getDateFormat().replace("yyyy", "uuuu"))
                    .withResolverStyle(ResolverStyle.STRICT);

            return LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static String formatDate(LocalDateTime date, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return date.format(formatter);
    }

    public static Timestamp parseTimestamp(String timestamp) {
        try {
            if (Objects.isNull(timestamp)) {
                return null;
            }
            Date date = DateTimeUtil.parseDate(timestamp);
            if (Objects.isNull(date)) {
                return null;
            }
            long time = date.getTime();
            return new Timestamp(time);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDateTime parseLocalDateTime(String dateStr, String pattern) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return LocalDateTime.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDateTime parseDateTime(String value) {
        if (StringUtils.isBlank(value)) return null;
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (Exception e) {
            return null;
        }
    }

    public static String formatLocalDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) return null;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return dateTime.format(formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null && toDate != null) {
            throw new BusinessException(ErrorCode.CMN_DATE_FROM_ERROR);
        }

        if (fromDate != null && toDate == null) {
            throw new BusinessException(ErrorCode.CMN_DATE_TO_ERROR);
        }

        if (fromDate == null) {
            return;
        }

        LocalDate today = LocalDate.now();
        if (fromDate.isAfter(today) || toDate.isAfter(today)) {
            throw new BusinessException(ErrorCode.CMN_DATE_NOT_EXCEED_TODAY);
        }

        if (fromDate.isAfter(toDate)) {
            throw new BusinessException(ErrorCode.CMN_DATE_RANGE_ERROR);
        }
    }

    public static void validateDateRange(LocalDate fromDate, LocalDate toDate, Integer maxMonths) {
        if (fromDate == null && toDate == null) {
            log.error(">> DateTimeUtil.validateDateRange() Both fromDate and toDate are required");
            throw new FieldValidationException(ErrorCode.CMN_PARAM_REQUIRED, AppConstants.KEY_START_DATE_AND_END_DATE);

        }
        validateDateRange(fromDate, toDate);
        LocalDate maxToDate = fromDate.plusDays(maxMonths * 31L - 1);

        if (fromDate.getDayOfMonth() == fromDate.lengthOfMonth()) {
            maxToDate = maxToDate.withDayOfMonth(maxToDate.lengthOfMonth());
        }

        if (toDate.isAfter(maxToDate)) {
            log.error(">> DateTimeUtil.validateDateRange() Date range exceeds {} months", maxMonths);
            throw new BusinessException(ErrorCode.CMN_DATE_RANGE_EXCEED, String.valueOf(maxMonths));
        }
    }

    public static LocalDateTime parseLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime();
    }

}



