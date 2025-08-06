package com.kylin.common.oss.service;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.strategy.PathStrategy;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 存储服务
 * 
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
public interface OssService {

  /**
   * 上传文件
   * 
   * @param file         文件
   * @param fileType     文件类型
   * @param pathStrategy 路径生成策略
   * @return 文件访问路径
   */
  String upload(MultipartFile file, FileType fileType, PathStrategy pathStrategy);

  /**
   * 上传文件
   * 
   * @param inputStream  文件流
   * @param fileName     文件名
   * @param fileType     文件类型
   * @param pathStrategy 路径生成策略
   * @return 文件访问路径
   */
  String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy);

  /**
   * 删除文件
   * 
   * @param filePath 文件路径
   * @return 是否删除成功
   */
  boolean delete(String filePath);

  /**
   * 获取文件访问URL
   * 
   * @param filePath 文件路径
   * @return 文件访问URL
   */
  String getFileUrl(String filePath);
}
