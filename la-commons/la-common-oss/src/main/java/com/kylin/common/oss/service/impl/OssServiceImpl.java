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