package com.construction.service.image.impl;

import com.cloudinary.Cloudinary;
import com.construction.config.properties.CloudinaryProperties;
import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ImageMapper;
import com.construction.dao.model.Image;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.SearchImageRequest;
import com.construction.dto.response.ImageResponse;
import com.construction.exception.BusinessException;
import com.construction.service.image.ImageService;
import com.construction.transformation.ImageMapperStruct;
import com.construction.utils.AuthUtils;
import com.construction.utils.PagingUtils;
import com.construction.utils.TraceUtil;
import com.construction.validation.validator.FileUploadValidator;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {
    private final ImageMapper imageMapper;
    private final ImageMapperStruct imageMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final Cloudinary cloudinary;
    private final CloudinaryProperties cloudinaryProperties;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.of(
            "createdAt", "CREATED_AT",
            "updatedAt", "UPDATED_AT"
    );
    private static final long MAX_IMAGE_SIZE_BYTES = 10L * 1024 * 1024; // 10MB

    @Override
    public PageResponse<ImageResponse, Image> findImages(SearchImageRequest request) {
        Map<String, Object> params = request.toMap();

        boolean hasPageNum = request.getPageNum() != null;
        boolean hasPageSize = request.getPageSize() != null;

        if (hasPageNum != hasPageSize) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        try {
            String orderBy = PagingUtils.buildOrderBy(
                    request.getSort(),
                    DEFAULT_ORDER_BY,
                    SORT_FIELD_MAP
            );

            if (hasPageNum) {
                pagingDelegate.startPage(request.getPageNum(), request.getPageSize());
            }

            if (orderBy != null && !orderBy.isBlank()) {
                PageMethod.orderBy(orderBy);
            }

            List<Image> images = imageMapper.findDynamicImages(params);

            if (CollectionUtils.isEmpty(images)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Image> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(images);
            }

            PageResponse<ImageResponse, Image> response = new PageResponse<>();
            response.setList(imageMapperStruct.toDTOList(images));
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ImageServiceImpl.findImages() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public ImageResponse findById(Long id) {
        Image image = getImageOrThrow(id);
        return imageMapperStruct.toDTO(image);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImageResponse upload(MultipartFile file, Long groupId) {
        FileUploadValidator.validate(file, com.construction.constant.FileType.IMAGE, MAX_IMAGE_SIZE_BYTES);

        if (!cloudinaryProperties.isConfigured()) {
            throw new BusinessException(MgmtErrorCode.IMAGE_UPLOAD_FAILED);
        }

        try {
            Map<String, Object> uploadParams = new HashMap<>();
            if (cloudinaryProperties.getFolder() != null && !cloudinaryProperties.getFolder().isBlank()) {
                uploadParams.put("folder", cloudinaryProperties.getFolder());
            }
            if (groupId != null) {
                uploadParams.put("context", "group_id=" + groupId);
            }

            Map result = cloudinary.uploader().upload(file.getBytes(), uploadParams);

            String publicId = (String) result.get("public_id");
            String secureUrl = (String) result.get("secure_url");
            String url = (String) result.get("url");
            String format = (String) result.get("format");
            String resourceType = (String) result.get("resource_type");

            Image image = new Image();
            image.setGroupId(groupId);
            image.setPublicId(publicId);
            image.setSecureUrl(secureUrl);
            image.setUrl(url);
            image.setFormat(format);
            image.setResourceType(resourceType);
            image.setFolder(cloudinaryProperties.getFolder());
            image.setStatus(BaseStatus.ACTV);
            image.setCreatedBy(AuthUtils.getUserId());

            int row = imageMapper.insertImage(image);
            log.info("[{}]>>> Uploaded image id={}, publicId={}, rows={}",
                    TraceUtil.getRequestId(), image.getId(), publicId, row);
            return imageMapperStruct.toDTO(image);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ImageServiceImpl.upload() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(MgmtErrorCode.IMAGE_UPLOAD_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteImage(Long id) {
        Image image = getImageOrThrow(id);

        if (image.getPublicId() != null && !image.getPublicId().isBlank()) {
            try {
                cloudinary.uploader().destroy(image.getPublicId(), new HashMap<>());
            } catch (Exception e) {
                log.error("[{}]>>> Cloudinary destroy failed for publicId={}: {}",
                        TraceUtil.getRequestId(), image.getPublicId(), e.getMessage(), e);
                throw new BusinessException(MgmtErrorCode.IMAGE_DELETE_FAILED);
            }
        }

        int row = imageMapper.deleteImage(id);
        log.info("[{}]>>> Deleted image id={}, publicId={}, rows={}",
                TraceUtil.getRequestId(), id, image.getPublicId(), row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteImageIfExists(Long imageId) {
        if (imageId == null) {
            return;
        }
        Image image = imageMapper.findByDynamicImage(Map.of("id", imageId));
        if (image == null) {
            log.warn("[{}]>>> Image {} not found, skip delete", TraceUtil.getRequestId(), imageId);
            return;
        }
        deleteImage(imageId);
    }

    private Image getImageOrThrow(Long id) {
        Image image = imageMapper.findByDynamicImage(Map.of("id", id));
        if (image == null) {
            throw new BusinessException(MgmtErrorCode.IMAGE_NOT_FOUND);
        }
        return image;
    }
}
