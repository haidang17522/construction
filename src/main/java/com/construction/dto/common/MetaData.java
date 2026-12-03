package com.construction.dto.common;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetaData {
    @JsonProperty(index = 1)
    private Number pageNo;
    @JsonProperty(index = 2)
    private Number pageSize;
    @JsonProperty(index = 3)
    @JsonAlias({"totalPages", "pages"})
    private Number totalPages;
    @JsonProperty(index = 4)
    private Number totalItems;
    @JsonProperty(index = 5)
    private Long totalElements;
    @JsonProperty(index = 6, value = "next")
    private Boolean isNext;
    @JsonProperty(index = 7, value = "prev")
    private Boolean isPrev;
}
