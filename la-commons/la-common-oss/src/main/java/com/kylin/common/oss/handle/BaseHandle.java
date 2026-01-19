package com.kylin.common.oss.handle;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.strategy.PathStrategy;

import java.io.InputStream;
import java.util.Map;

/**
 * 存储处理器接口
 *
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
public interface BaseHandle {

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
     * 获取临时文件访问URL
     *
     * @param filePath 文件路径
     * @return 文件访问URL
     */
    String getTempFileUrl(String filePath);

    /**
     * 获取文件访问URL
     *
     * @param filePath 文件路径
     * @return 文件访问URL
     */
    String getFileUrl(String filePath);

    /**
     * 是否支持前端直传
     *
     * @return true-支持，false-不支持
     */
    boolean supportDirectUpload();

    /**
     * 生成前端直传的签名和Policy
     *
     * @param fileType    文件类型
     * @param maxFileSize 最大文件大小（字节）
     * @param expireTime  过期时间（秒）
     * @return 包含签名、Policy等信息的Map，如果不支持直传则返回null
     */
    Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime);



    /**
     * 从临时文件url中获取文件的key
     * @param fileUrl    临时文件url
     */
    String formatFileKey(String fileUrl);
}
