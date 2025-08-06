package com.kylin.common.oss.strategy.impl;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.strategy.PathStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 按日期分类的路径生成策略
 * 
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
@Component
public class DatePathStrategy implements PathStrategy {

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

  @Override
  public String generatePath(String fileName, FileType fileType) {
    // 获取文件扩展名
    String extension = fileName.substring(fileName.lastIndexOf("."));

    // 生成日期路径
    String datePath = LocalDate.now().format(DATE_FORMATTER);

    // 生成唯一文件名
    String uniqueFileName = UUID.randomUUID().toString().replace("-", "") + extension;

    // 组合完整路径：类型/年/月/日/文件名
    return fileType.getPath() + "/" + datePath + "/" + uniqueFileName;
  }
}