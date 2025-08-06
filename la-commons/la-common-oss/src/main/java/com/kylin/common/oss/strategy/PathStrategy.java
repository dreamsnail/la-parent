package com.kylin.common.oss.strategy;

import com.kylin.common.oss.enums.FileType;

/**
 * 文件路径生成策略
 * 
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
public interface PathStrategy {

  /**
   * 生成文件存储路径
   * 
   * @param fileName 原始文件名
   * @param fileType 文件类型
   * @return 存储路径
   */
  String generatePath(String fileName, FileType fileType);
}