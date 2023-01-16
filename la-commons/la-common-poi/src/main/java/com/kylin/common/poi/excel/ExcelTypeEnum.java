package com.kylin.common.poi.excel;

/***
 * @Description: Excel 类型枚举
 * @Author: gonghe 
 * @Date: 2021/3/8 14:29
 * @Param: 
 * @Return 
 **/
public enum ExcelTypeEnum {
    XLS("xls"), XLSX("xlsx");
    private String value;

    ExcelTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
