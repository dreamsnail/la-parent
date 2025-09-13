package com.kylin.common.oss.controller;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.service.OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * OSS相关接口
 * 
 * @author wuhao
 * @version 1.0 - 2025/1/3
 */
@Slf4j
@RestController
@RequestMapping("/oss")
@RequiredArgsConstructor
public class OssController {

  private final OssService ossService;

  // 已经迁移到cms模块

  /**
   * 获取前端直传凭证
   * 
   * @param fileType    文件类型 (ad, article, avatar, other)
   * @param maxFileSize 最大文件大小（字节），可选，默认10MB
   * @param expireTime  过期时间（毫秒），可选，默认30分钟
   * @return 上传凭证信息
   */
//  @GetMapping("/direct/upload/credentials")
//  public Map<String, Object> getDirectUploadPolicy(
//      @RequestParam String fileType,
//      @RequestParam(required = false) Long maxFileSize,
//      @RequestParam(required = false) Long expireTime) {
//
//    log.info("获取前端直传凭证，文件类型: {}, 最大大小: {}, 过期时间: {}",
//        fileType, maxFileSize, expireTime);
//
//    try {
//      FileType type = FileType.getByPath(fileType);
//      return ossService.getDirectUploadPolicy(type, maxFileSize, expireTime);
//    } catch (Exception e) {
//      log.error("获取前端直传凭证失败", e);
//      Map<String, Object> errorResult = new HashMap<>();
//      errorResult.put("code", 500);
//      errorResult.put("message", "获取上传凭证失败: " + e.getMessage());
//      errorResult.put("data", null);
//      return errorResult;
//    }
//  }

  /**
   * 获取前端直传凭证（简化版）
   * 
   * @param fileType 文件类型
   * @return 上传凭证信息
   */
//  @GetMapping("/direct/upload/policy/{fileType}")
//  public Map<String, Object> getDirectUploadPolicySimple(@PathVariable String fileType) {
//    return getDirectUploadPolicy(fileType, null, null);
//  }
}
