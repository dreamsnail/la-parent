package com.kylin.common.oss.service.impl;

import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.strategy.PathStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 直传凭证参数收敛的测试：maxFileSize/expireTime 一般由客户端传入，
 * 必须在服务端收敛到上限内，避免调用方给自己签一张"超大文件 + 超长有效期"的凭证。
 */
class OssServiceImplTest {

    private static final long MB = 1024 * 1024;

    /** 记录最终传给存储实现的参数 */
    private RecordingHandle handle;
    private OssServiceImpl ossService;

    static class RecordingHandle implements BaseHandle {
        long receivedMaxFileSize;
        long receivedExpireTime;

        @Override
        public Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
            this.receivedMaxFileSize = maxFileSize;
            this.receivedExpireTime = expireTime;
            return new HashMap<>();
        }

        @Override
        public boolean supportDirectUpload() {
            return true;
        }

        @Override
        public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
            return null;
        }

        @Override
        public boolean delete(String filePath) {
            return false;
        }

        @Override
        public String getTempFileUrl(String filePath) {
            return null;
        }

        @Override
        public String getFileUrl(String filePath) {
            return null;
        }

        @Override
        public String formatFileKey(String fileUrl) {
            return null;
        }
    }

    @BeforeEach
    void setUp() {
        handle = new RecordingHandle();
        OssProperties properties = new OssProperties();
        properties.setType(OssProperties.Type.LOCAL);
        Map<String, BaseHandle> handleMap = new HashMap<>();
        handleMap.put("localHandle", handle);
        ossService = new OssServiceImpl(properties, handleMap);
    }

    @Test
    void usesDefaultsWhenCallerPassesNothing() {
        ossService.getDirectUploadPolicy(FileType.OTHER, null, null);

        assertThat(handle.receivedMaxFileSize).isEqualTo(10 * MB);
        assertThat(handle.receivedExpireTime).isEqualTo(30 * 60);
    }

    @Test
    void keepsCallerValueWhenWithinLimit() {
        ossService.getDirectUploadPolicy(FileType.OTHER, 20 * MB, 60L * 60);

        assertThat(handle.receivedMaxFileSize).isEqualTo(20 * MB);
        assertThat(handle.receivedExpireTime).isEqualTo(60 * 60);
    }

    @Test
    void clampsOversizedFileSizeToUpperBound() {
        ossService.getDirectUploadPolicy(FileType.OTHER, 10 * 1024 * MB, null);

        assertThat(handle.receivedMaxFileSize).isEqualTo(100 * MB);
    }

    @Test
    void clampsOverlongExpireTimeToUpperBound() {
        ossService.getDirectUploadPolicy(FileType.OTHER, null, 365L * 24 * 60 * 60);

        assertThat(handle.receivedExpireTime).isEqualTo(2 * 60 * 60);
    }

    @Test
    void fallsBackToDefaultsForNonPositiveValues() {
        ossService.getDirectUploadPolicy(FileType.OTHER, 0L, -1L);

        assertThat(handle.receivedMaxFileSize).isEqualTo(10 * MB);
        assertThat(handle.receivedExpireTime).isEqualTo(30 * 60);
    }
}
