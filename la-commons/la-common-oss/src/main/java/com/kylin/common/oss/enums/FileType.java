package com.kylin.common.oss.enums;

import lombok.Getter;

/**
 * 文件类型枚举
 * 
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
@Getter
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
   * 身份证
   */
  IDCARD("idcard"),

  /**
   * 企业资质
   */
  ENTERPRISE("enterprise"),

  /** 登记 */
  CHECK("check"),


  /** 二维码 */
  QRCODE("qrcode"),

  /**
   * 其他类型
   */
  OTHER("other");

  private final String path;

  FileType(String path) {
    this.path = path;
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
    if (FileType.IDCARD.getPath().equals(type)) {
      return FileType.IDCARD;
    }
    if (FileType.ENTERPRISE.getPath().equals(type)) {
      return FileType.ENTERPRISE;
    }
    if (FileType.CHECK.getPath().equals(type)) {
      return FileType.CHECK;
    }
    return FileType.OTHER;
  }
}