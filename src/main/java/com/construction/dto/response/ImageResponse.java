package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageResponse {
    private String idHashed;
    private String groupIdHashed;
    private String publicId;
    private String secureUrl;
    private String url;
    private String format;
    private String resourceType;
    private String folder;
    private String status;
}
