package com.kylin.common.oss.enums;

/**
 * 文件类型枚举
 * 
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
public enum FileType {

  /**
   * 广告图片
   */
  AD("ad"),

  /**
   * 文章图片
   */
  ARTICLE("article"),

  /**
   * 用户头像
   */
  AVATAR("avatar"),

  /**
   * 其他类型
   */
  OTHER("other");

  private final String path;

  FileType(String path) {
    this.path = path;
  }

  public String getPath() {
    return path;
  }

  public static FileType getByPath(String type) {
    if (FileType.AD.getPath().equals(type)) {
      return FileType.AD;
    }
    if (FileType.ARTICLE.getPath().equals(type)) {
      return FileType.ARTICLE;
    }
    if (FileType.AVATAR.getPath().equals(type)) {
      return FileType.AVATAR;
    }
    return FileType.OTHER;
  }
}