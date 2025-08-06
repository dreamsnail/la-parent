package com.kylin.common.weixin.mp.domain.template;

/**
 * 模版数据
 *
 * @author wuhao
 * @version 1.0 - 2019-03-22
 */
public class TemplateData {

    private String name;
    private String color;
    private String value;

    public TemplateData(){}

    public TemplateData(String name,String value){
        this.name = name;
        this.value = value;
    }

    public TemplateData(String name,String value,String color){
        this.name = name;
        this.value = value;
        this.color = color;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
