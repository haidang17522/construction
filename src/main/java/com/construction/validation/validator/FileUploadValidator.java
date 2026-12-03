package com.construction.validation.validator;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.FileType;
import com.construction.exception.BusinessException;
import com.construction.exception.FieldValidationException;
import org.springframework.web.multipart.MultipartFile;

public class FileUploadValidator {

    public static void validate(MultipartFile file, FileType type, Long maxFileSize) {

        if (isEmpty(file)) {
            throw new BusinessException(ErrorCode.CMN_FILE_EMPTY);
        }

        if (!hasValidExtension(file.getOriginalFilename(), type)) {
            throw new BusinessException(ErrorCode.CMN_FILE_INVALID_EXTENSION);
        }

        if (exceedsMaxSize(file, maxFileSize)) {
            String message = maxFileSize +" "+ AppConstants.BYTES;
            throw new FieldValidationException(ErrorCode.CMN_FILE_UPLOAD_LARGE, message);
        }

        if (!hasValidContentType(file.getContentType(), type)) {
            throw new BusinessException(ErrorCode.CMN_FILE_INVALID_FORMAT);
        }
    }

    public static boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }

    public static boolean exceedsMaxSize(MultipartFile file, long maxFileSize) {
        return file.getSize() > maxFileSize;
    }

    public static boolean hasValidExtension(String filename, FileType type) {
        if (filename == null || filename.isBlank()) {
            return false;
        }
        String lowerFilename = filename.toLowerCase();
        return type.getExtensions().stream().anyMatch(lowerFilename::endsWith);
    }

    public static boolean hasValidContentType(String contentType, FileType type) {
        return contentType != null && type.getMimeTypes().contains(contentType);
    }

}
