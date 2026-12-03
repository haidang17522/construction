package com.construction.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.MediaType;

import java.util.List;

@Getter
@AllArgsConstructor
public enum FileType {
    EXCEL(
            List.of(".xlsx", ".xls"),
            List.of(
                    AppConstants.MIME_TYPE_EXCEL_XLSX,
                    AppConstants.MIME_TYPE_EXCEL_XLS
            )
    ),

    PDF(
            List.of(".pdf"),
            List.of(MediaType.APPLICATION_PDF_VALUE)
    ),

    CSV(
            List.of(".csv"),
            List.of(
                    AppConstants.MIME_TYPE_CSV,
                    AppConstants.MIME_TYPE_EXCEL_XLS,
                    MediaType.TEXT_PLAIN_VALUE
            )
    );

    private final List<String> extensions;
    private final List<String> mimeTypes;

    public String getDefaultExtension() {
        return extensions.get(0);
    }

    public String getDefaultMimeType() {
        return mimeTypes.get(0);
    }
}
