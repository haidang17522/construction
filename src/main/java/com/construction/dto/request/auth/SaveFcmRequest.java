package com.construction.dto.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for saving Firebase Cloud Messaging (FCM) token")
public class SaveFcmRequest {

    @Schema(description = "The FCM device token used for receiving push notifications", example = "bk3RNwTe3H0:CI2k_HHwgIpoDKCIZvvDMExUdFQ3P1...")
    private String fcmToken;

    @Schema(description = "The client channel or platform (e.g., WEB, IOS, ANDROID)", example = "WEB")
    private String currentChannel;

}
