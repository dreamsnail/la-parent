package com.kylin.common.poi.excel.handler;

import java.util.Map;

/**
 * 字典处理器
 * 主要用于处理dict逻辑
 *
 * @author wuhao
 * @version 1.0 - 2021-03-17
 */
public interface ExcelDictService {

    Map<String, Object> toNameMap(String dict);

    Map<String, Object> toValueMap(String dict);
}
