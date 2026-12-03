package com.construction.constant;

/**
 * Identifies which authentication channel initiated the consent flow.
 * Controls whether OTP generation/verification is required.
 *
 * <ul>
 *   <li>{@link #PASSWORD} — standard username/password login; MFA (OTP) is mandatory.</li>
 *   <li>{@link #QR}       — QR-code scan; the scan itself authenticates the user, no OTP needed.</li>
 *   <li>{@link #APP_TO_APP} — app-to-app handshake; authenticated by the originating app, no OTP needed.</li>
 *   <li>{@link #DECOUPLE} — PIS Decoupled; App tự xác thực user ngoài WebView (push notification / app-to-app), không cần OTP server-side.</li>
 * </ul>
 *
 * Add new values here as new auth channels are introduced; update {@link #requiresMfa()} if needed.
 */
public enum AuthFlowType {
    NONE,
    PASSWORD,
    QR,
    APP_TO_APP,
    /** PIS Decoupled — App tự xác thực user ngoài WebView (push notification / app-to-app), không cần OTP server-side. */
    DECOUPLE;

    /**
     * Returns {@code true} if this flow requires OTP generation and verification.
     * Flows that already carry strong authentication (QR scan, app-to-app) return {@code false}.
     */
    public boolean requiresMfa() {
        return this == PASSWORD;
    }

    public static AuthFlowType fromValue(String value) {
        if (value == null || value.isBlank()) {
            return PASSWORD; // safe default — always enforce MFA when unknown
        }
        for (AuthFlowType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return PASSWORD;
    }
}
