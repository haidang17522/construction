package com.construction.utils;

import com.construction.constant.ErrorCode;
import com.construction.dao.model.RequestContext;
import com.construction.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import ua_parser.Parser;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class RequestContextUtil {
    private static final String API_SEGMENT = "/api";

    private RequestContextUtil() {
    }
    private static final Parser PARSER = new Parser();

    public static final String[] HEADERS_TO_TRY =
            {"X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR",
                    "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR",
                    "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};
    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";

    private static final String HEADER_PSU_IP_ADDRESS = "PSU-IP-Address";
    private static final String HEADER_PSU_USER_AGENT = "PSU-User-Agent";
    private static final String HEADER_PSU_DEVICE_OS = "PSU-Device-OS";

    /**
     * Constructs a {@link RequestContext} object by extracting relevant headers from the request.
     * This context is typically used for auditing, security filtering, or business logic
     * that depends on the requester's environment.
     *
     * @param request The incoming HTTP request.
     * @return A populated {@link RequestContext} object.
     */
    public static RequestContext getRequestContext(HttpServletRequest request) {

        RequestContext rc = new RequestContext();

        // 1. Device ID (from header or fallback)
        rc.setDeviceId(
                request.getHeader("X-Device-Id") != null ? request.getHeader("X-Device-Id") : "unknown");

        // 2. Channel (mobile / web / teller / api)
        rc.setChannel(request.getHeader("X-Channel") != null ? request.getHeader("X-Channel") : "web");

        // 3. Get IP (handle proxy + load balancer)
        rc.setClientIp(getClientIpAddress(request));

        // 4. User-Agent
        String ua = request.getHeader("User-Agent");
        rc.setUserAgent(ua != null ? ua : "unknown");

        // 5. Accept-Language
        rc.setAcceptLanguage(request.getHeader("Accept-Language"));

        // 6. Get version of master data
        rc.setVersion(request.getHeader("X-Version"));

        // 7. Get request-id
        rc.setRequestId(request.getHeader("x-request-id"));

        // 8. Get DeviceName
        rc.setDeviceName(getBrowserInfo(request));
        return rc;
    }


    public static String getBrowserInfo(HttpServletRequest request) {
        try {
            if (request == null) {
                return "";
            }
            String userAgent = request.getHeader("User-Agent");
            log.info("======RequestContextUtil getBrowserInfo() userAgent={}", userAgent);
            ua_parser.Client client = PARSER.parse(userAgent);
            return buildClientInfo(client);
        } catch (Exception e) {
            log.error("[{}]>>>  RequestContextUtil getBrowserInfo()  ERROR {}", e.getMessage(), TraceUtil.getRequestId());
        }
        return "";
    }

    private static String buildClientInfo(ua_parser.Client client) {
        if (client == null) {
            return "";
        }

        String os = joinNonBlank(
                normalize(client.os != null ? client.os.family : null),
                normalize(client.os != null ? client.os.major : null)
        );

        String browserVersion = joinVersion(
                normalize(client.userAgent != null ? client.userAgent.major : null),
                normalize(client.userAgent != null ? client.userAgent.minor : null)
        );

        String browser = joinNonBlank(
                normalize(client.userAgent != null ? client.userAgent.family : null),
                browserVersion
        );

        return Stream.of(os, browser)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" | "));
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank() || "Other".equalsIgnoreCase(value)) {
            return null;
        }
        return value.trim();
    }

    private static String joinNonBlank(String... values) {
        return Arrays.stream(values)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "));
    }

    private static String joinVersion(String... values) {
        return Arrays.stream(values)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("."));
    }

    public static Long getVersion(HttpServletRequest request) {
        String version = getRequestContext(request).getVersion();

        if (StringUtils.isBlank(version)) {
            log.error("[{}]>>>  RequestContextUtil getVersion()  ERROR: Version header is missing or blank", TraceUtil.getRequestId());
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        try {
            return Long.parseLong(version.trim());
        } catch (NumberFormatException e) {
            log.error("[{}]>>>  RequestContextUtil getVersion()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
    }

    /**
     * Resolves the real client IP address by checking multiple proxy headers.
     * If the request is from localhost, it attempts to resolve the actual host machine IP.
     *
     * @param request The current HTTP request.
     * @return The most likely real public/private IP address of the client.
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        String ipAddress = "";

        for (String header : HEADERS_TO_TRY) {
            ipAddress = request.getHeader(header);
            if (ipAddress != null && !ipAddress.isEmpty() && !"unknown".equalsIgnoreCase(ipAddress)) {
                break;
            }
        }
        if (StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
            log.info("ipAddress is empty or unknown, mapping to remote address: {}", ipAddress);
            if (LOCALHOST_IPV4.equals(ipAddress) || LOCALHOST_IPV6.equals(ipAddress)) {
                try {
                    InetAddress inetAddress = InetAddress.getLocalHost();
                    ipAddress = inetAddress.getHostAddress();
                } catch (UnknownHostException e) {
                    log.error("Failed to get local host address, UnknownHostException occurred", e);
                }
            }
        }
        if (!StringUtils.isEmpty(ipAddress) && ipAddress.length() > 15 && ipAddress.indexOf(",") > 0) {
            ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
        }
        log.info("returning ip address={}", ipAddress);
        return ipAddress;
    }

    /**
     * Reconstructs the full request URI including the query string (if present).
     * Useful for logging exactly which resource and parameters were accessed.
     *
     * @param request The current HTTP request.
     * @return The full URI (e.g., "/api/v1/users?status=active").
     */
    public static String buildFullUri(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        if (queryString != null) {
            uri += "?" + queryString;
        }
        return uri;
    }

    /**
     * Extracts the path part after "/api" from a full URL or request path.
     * Example:
     * https://domain/api/apps/123 -> apps/123
     *
     * @param urlOrPath Full URL or request path.
     * @return Path after "/api", including query string if present.
     */
    public static String extractPathAfterApi(String urlOrPath) {
        if (StringUtils.isBlank(urlOrPath)) {
            throw new IllegalArgumentException("urlOrPath must not be blank");
        }

        URI uri = URI.create(urlOrPath);
        String path = uri.getPath();

        if (StringUtils.isBlank(path)) {
            throw new IllegalArgumentException("urlOrPath does not contain a valid path");
        }

        int apiIndex = path.indexOf(API_SEGMENT);
        if (apiIndex < 0) {
            throw new IllegalArgumentException("urlOrPath does not contain '/api' segment");
        }

        String extractedPath = path.substring(apiIndex + API_SEGMENT.length());
        extractedPath = StringUtils.removeStart(extractedPath, "/");

        String query = uri.getQuery();
        return query == null ? extractedPath : extractedPath + "?" + query;
    }

    // =========================
    // GLOBAL ACCESS METHODS (FIXED)
    // =========================
    private static HttpServletRequest getRequestSafely() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            return (attrs != null) ? attrs.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String getRequestId() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) return null;

        return request.getHeader("X-Request-Id");
    }

    public static String getClientIp() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) return null;

        return getClientIpAddress(request);
    }

    public static String getUserAgent() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) return null;

        return request.getHeader("User-Agent");
    }

    public static String getPsuIpAddress() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) {
            return null;
        }

        return request.getHeader(HEADER_PSU_IP_ADDRESS);
    }

    public static String getPsuUserAgent() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) {
            return null;
        }

        return request.getHeader(HEADER_PSU_USER_AGENT);
    }

    public static String getPsuDeviceOs() {
        HttpServletRequest request = getRequestSafely();
        if (request == null) {
            return null;
        }

        return request.getHeader(HEADER_PSU_DEVICE_OS);
    }
}
