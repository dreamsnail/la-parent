package com.kylin.common.media;

import lombok.Data;

/**
 * 视频类相关属性信息
 *
 * @author wuhao
 * @version 1.0 - 2020-05-27
 */
@Data
public class VideoInfo {

    /** 视频格式 */
    private String format;
    /** 视频帧宽 */
    private int width;
    /** 视频帧高 */
    private int height;
    /** 视频时长，单位ms */
    private long times;
    /** 视频大小 kb */
    private long size;

}
