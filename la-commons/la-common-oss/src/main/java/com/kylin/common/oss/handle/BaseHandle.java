package com.kylin.common.oss.handle;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.strategy.PathStrategy;

import java.io.InputStream;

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
     * 获取文件访问URL
     * 
     * @param filePath 文件路径
     * @return 文件访问URL
     */
    String getFileUrl(String filePath);
}
