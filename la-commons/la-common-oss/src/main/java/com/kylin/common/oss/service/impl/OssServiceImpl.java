package com.kylin.common.oss.service.impl;

import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.service.OssService;
import com.kylin.common.oss.strategy.PathStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * 存储服务实现
 *
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {

  private final OssProperties ossProperties;
  private final Map<String, BaseHandle> handleMap;

  /** 默认最大文件大小：10MB */
  private static final long DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024;

  /** 默认过期时间：30分钟 */
  private static final long DEFAULT_EXPIRE_TIME = 30 * 60;

  /** 直传凭证允许的最大文件大小上限：100MB */
  private static final long MAX_ALLOWED_FILE_SIZE = 100L * 1024 * 1024;

  /** 直传凭证允许的最长有效期：2 小时 */
  private static final long MAX_ALLOWED_EXPIRE_TIME = 2 * 60 * 60;

  @Override
  public String upload(MultipartFile file, FileType fileType, PathStrategy pathStrategy) {
    try {
      return upload(file.getInputStream(), file.getOriginalFilename(), fileType, pathStrategy);
    } catch (IOException e) {
      log.error("文件上传失败", e);
      throw new RuntimeException("文件上传失败", e);
    }
  }

  @Override
  public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
    BaseHandle handle = getHandle();
    return handle.upload(inputStream, fileName, fileType, pathStrategy);
  }

  @Override
  public boolean delete(String filePath) {
    BaseHandle handle = getHandle();
    return handle.delete(filePath);
  }

  @Override
  public String getFileUrl(String filePath) {
    BaseHandle handle = getHandle();
    return handle.getFileUrl(filePath);
  }
  @Override
  public String getTempFileUrl(String filePath) {
    BaseHandle handle = getHandle();
    return handle.getTempFileUrl(filePath);
  }

  @Override
  public boolean supportDirectUpload() {
    BaseHandle handle = getHandle();
    return handle.supportDirectUpload();
  }

  @Override
  public Map<String, Object> getDirectUploadPolicy(FileType fileType, Long maxFileSize, Long expireTime) {
    // 参数默认值处理。maxFileSize/expireTime 一般来自客户端请求，必须在服务端收敛到上限内，
    // 否则调用方可以给自己签一张"超大文件 + 超长有效期"的直传凭证。
    long actualMaxFileSize = clamp(maxFileSize, DEFAULT_MAX_FILE_SIZE, MAX_ALLOWED_FILE_SIZE);
    long actualExpireTime = clamp(expireTime, DEFAULT_EXPIRE_TIME, MAX_ALLOWED_EXPIRE_TIME);

    try {
      BaseHandle handle = getHandle();

      if (handle.supportDirectUpload()) {
        // 获取直传Policy
        Map<String, Object> policyData = handle.generateDirectUploadPolicy(
            fileType, actualMaxFileSize, actualExpireTime);
        log.info("生成{}直传凭证成功，文件类型: {}", ossProperties.getType(), fileType);
        return policyData;
      } else {
        throw new RuntimeException("当前存储类型不支持前端直传");
      }
    } catch (Exception e) {
      throw new RuntimeException("获取上传凭证失败", e);
    }
  }

  @Override
  public Map<String, Object> getDirectUploadPolicy(FileType fileType) {
    return getDirectUploadPolicy(fileType, null, null);
  }

  @Override
  public String formatFileKey(String fileUrl) {
    BaseHandle handle = getHandle();
    return handle.formatFileKey(fileUrl);
  }


  /**
   * 取值收敛：为空时用默认值，超过上限时收敛到上限，非正数视为非法同样退回默认值。
   *
   * @param value        调用方传入的值，可为 null
   * @param defaultValue 默认值
   * @param maxValue     允许的上限
   * @return 收敛后的取值
   */
  private long clamp(Long value, long defaultValue, long maxValue) {
    if (value == null || value <= 0) {
      return defaultValue;
    }
    return Math.min(value, maxValue);
  }

  /**
   * 获取对应的处理器
   *
   * @return 处理器实例
   */
  private BaseHandle getHandle() {
    String handleName = ossProperties.getType().name().toLowerCase() + "Handle";
    BaseHandle handle = handleMap.get(handleName);
    if (handle == null) {
      throw new RuntimeException("未找到对应的存储处理器: " + handleName);
    }
    return handle;
  }
}
