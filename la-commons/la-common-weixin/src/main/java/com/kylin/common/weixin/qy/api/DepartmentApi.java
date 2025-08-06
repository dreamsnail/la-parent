package com.kylin.common.weixin.qy.api;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import com.kylin.common.weixin.qy.domain.common.ResponseEntity;
import com.kylin.common.weixin.qy.domain.department.Department;
import com.kylin.common.weixin.common.util.WxRequest;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 部门管理
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
public class DepartmentApi {

    /**
     * 获取部门列表
     * 
     * @param accessToken
     * @param id
     * @return
     */
    public static ResponseEntity<List<Department>> getDepartmentList(String accessToken, String id) {
        String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/department/list?access_token=%s", accessToken);
        if (StringUtils.isNotBlank(id)) {
            url += "&id=" + id;
        }
        JSONObject result = WxRequest.get(url);
        int errcode = result.getIntValue("errcode");
        String errmsg = result.getString("errmsg");
        JSONArray departments = result.getJSONArray("department");
        return ResponseEntity.<List<Department>>builder()
                .errcode(errcode)
                .errmsg(errmsg)
                .data(departments.toJavaList(Department.class, JSONReader.Feature.SupportSmartMatch))
                .build();
    }
}
