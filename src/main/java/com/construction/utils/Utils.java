package com.construction.utils;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.util.ObjectUtils;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
public class Utils {
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            // ignore unknown fields
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            // Jackson 3 default true -> giữ hành vi cũ: null cho field primitive = giá trị mặc định
            .configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false)
            .findAndAddModules().build();

    private Utils() {
    }

    public static boolean isOptimisticLockValid(String updateTime, LocalDateTime updateTimeCurrent) {
        if (updateTime == null || updateTimeCurrent == null) {
            return true;
        }

        String updateTimeCurrentStr =
                Utils.parseSafeDateString(updateTimeCurrent, AppConstants.DATE_FORMAT_DD_MM_YYYY_TIME);

        return StringUtils.equals(updateTimeCurrentStr, updateTime);
    }

    public static boolean isOptimisticLockValid(LocalDateTime updateTime,
                                                LocalDateTime updateTimeCurrent) {
        if (updateTime == null || updateTimeCurrent == null) {
            return true;
        }

        return updateTime.isEqual(updateTimeCurrent);
    }

    /**
     * Check Object có rỗng hay không (String, List,...)
     */
    public static boolean isBlankObject(Object obj) {
        boolean isEmpty = ObjectUtils.isEmpty(obj);

        if (isEmpty) {
            return true;
        }

        if (obj instanceof CharSequence charSequence) {
            return StringUtils.isBlank(charSequence);
        }

        if (obj instanceof Collection<?> collection) {
            return collection.stream().anyMatch(Utils::isBlankObject);
        }

        if (obj.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(obj); i++) {
                if (isBlankObject(Array.get(obj, i))) {
                    return true;
                }
            }
        }

        return false;
    }

    // --------- parse data -----------
    public static Long parseSafeLong(String str) {
        try {
            return Long.parseLong(str);
        } catch (Exception e) {
            log.error("Failed to parse Long from object: {}", str, e);
            return 0L;
        }
    }

    public static String parseSafeDateString(LocalDateTime date, String pattern) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return date.format(formatter);
        } catch (Exception e) {
            return Strings.EMPTY;
        }
    }

    public static LocalDateTime parseSafeLocalDateTime(String dateStr, String pattern) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return LocalDateTime.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDate parseSafeLocalDate(String dateStr, String pattern) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static Long getIdByHash(String idHashed) {
        Long id = null;
        try {
            id = HashIdUtil.decode(idHashed);
            if (id == null) {
                throw new Exception("*** ERROR: ID is null ***");
            }
        } catch (Exception ex) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }
        return id;
    }

    public static String generateId() {
        long now = System.currentTimeMillis(); // 13 digits
        String timePart = Long.toHexString(now); // sortable

        String randomPart = UUID.randomUUID().toString().replace("-", "");

        return timePart + "-" + randomPart.substring(0, 16);
    }

    public static String generateRequestId() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 5).toUpperCase();

        return datePart + randomPart;
    }

    public static String generatePaymentTransId(String channel) {
        final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

        String timestamp = LocalDateTime.now().format(FORMATTER);
        int random = new SecureRandom().nextInt(1, 9);

        return channel + timestamp + random;
    }

    public static void blankStringThrows(String value,
                                         Supplier<? extends RuntimeException> exceptionSupplier) {
        if (StringUtils.isBlank(value)) {
            throw exceptionSupplier.get();
        }
    }


    // --------- parse data -----------

    /**
     * Kiểm tra các phần tử trong danh sách có key là duy nhất.
     *
     * @param list         Danh sách cần kiểm tra
     * @param keyExtractor Hàm trích xuất key từ mỗi phần tử
     * @param <T>          Kiểu phần tử trong danh sách
     * @param <K>          Kiểu key cần kiểm tra
     * @return true nếu tất cả key là duy nhất, ngược lại false
     */
    public static <T, K> boolean ensureUnique(List<T> list, Function<T, K> keyExtractor) {
        Set<K> seen = new HashSet<>();
        for (T item : list) {
            K key = keyExtractor.apply(item);
            if (!seen.add(key)) {
                return false;
            }
        }
        return true;
    }

    public static BigDecimal parseSafeBigDecimal(String str) {
        try {
            if (str == null || str.isBlank()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(str.trim());
        } catch (NumberFormatException e) {
            log.error("Failed to parse BigDecimal from string: {}", str, e);
            return BigDecimal.ZERO;
        }
    }

    public static String maskString(String str, String mask, int s, int e) {
        if (str == null || str.trim().isEmpty()) {
            return "";
        } else {
            if (str.length() <= (s + e)) {
                return str;
            } else {
                int l = str.length() - e;
                StringBuilder stringBuilder = new StringBuilder(str.substring(0, s));
                for (int i = s; i < l; i++) {
                    stringBuilder.append(mask);
                }
                stringBuilder.append(str, l, str.length());
                return stringBuilder.toString();
            }
        }
    }

    /**
     * Deep clone object
     */
    public static <T> T deepClone(T source, Class<T> clazz) {
        if (source == null) {
            return null;
        }
        try {
            byte[] bytes = OBJECT_MAPPER.writeValueAsBytes(source);
            return OBJECT_MAPPER.readValue(bytes, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deep clone object", e);
        }
    }

    /**
     * Deep clone generic object
     */
    public static <T> T deepClone(T source, TypeReference<T> typeReference) {
        if (source == null) {
            return null;
        }
        try {
            byte[] bytes = OBJECT_MAPPER.writeValueAsBytes(source);
            return OBJECT_MAPPER.readValue(bytes, typeReference);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deep clone object", e);
        }
    }

    public static <T> List<T> emptyIfNull(List<T> values) {
        return values == null ? List.of() : values;
    }

    public static  <T> List<T> safeList(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }

}
