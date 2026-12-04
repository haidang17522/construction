package com.construction.dto.request.image;

import com.construction.dto.request.PageSearchRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tim kiem nhom hinh anh")
public class SearchImageGroupRequest extends PageSearchRequest {

    @Schema(description = "Ma nhom")
    private String code;

    @Schema(description = "Tu khoa")
    private String keyword;

    @Schema(description = "Trang thai")
    private String status;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("code", this.code);
        map.put("keyword", this.keyword);
        map.put("status", this.status);
        return map;
    }
}
