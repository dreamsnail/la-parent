package com.kylin.common.oss.handle.impl;

import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.strategy.PathStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * 本地存储实现
 *
 * @author wuhao
 * @version 1.0 - 2025/6/8
 */
@Slf4j
@Component("localHandle")
@RequiredArgsConstructor
public class LocalHandle implements BaseHandle {

    private final OssProperties ossProperties;

    @Override
    public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
        try {
            // 使用路径策略生成存储路径
            String filePath = pathStrategy.generatePath(fileName, fileType);
            Path path = Paths.get(ossProperties.getLocal().getPath(), filePath);

            // 确保目录存在
            Files.createDirectories(path.getParent());

            // 保存文件
            Files.copy(inputStream, path);

            return filePath;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public boolean delete(String filePath) {
        try {
            Path path = Paths.get(ossProperties.getLocal().getPath(), filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("文件删除失败", e);
            return false;
        }
    }

    @Override
    public String getFileUrl(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return null;
        }
        return ossProperties.getLocal().getDomain() + "/" + filePath;
    }

    @Override
    public String getTempFileUrl(String filePath) {
        return null;
    }

    @Override
    public boolean supportDirectUpload() {
        // 本地存储不支持前端直传
        return false;
    }

    @Override
    public Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
        // 本地存储不支持前端直传
        return null;
    }

    @Override
    public String formatFileKey(String fileUrl) {
        return fileUrl;
    }

}
