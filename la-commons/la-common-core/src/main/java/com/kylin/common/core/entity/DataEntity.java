package com.kylin.common.core.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 通用数据实体类
 *
 * @author wuhao
 * @version 1.0 - 2019-02-13
 */
@Setter
public abstract class DataEntity<T extends DataEntity<?>> extends Model<T> {

    /**状态类型： 正常 */
    public static final String STATUS_NORMAL = "0";
    /**状态类型： 禁用 */
    public static final String STATUS_DISABLE = "1";

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;
    
    /** 创建者ID */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(hidden = true)
    protected Long createBy;

    /** 创建时间 */
    @OrderBy(sort = 2)
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    protected Date createTime;

    /** 更新者ID */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(hidden = true)
    protected Long updateBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(hidden = true)
    protected Date updateTime;

    /** 状态 */
    @TableField(whereStrategy = FieldStrategy.NOT_NULL)
    @ApiModelProperty(value = "状态，1正常；2禁用")
    protected String status;

    /** 逻辑删除值 */
    @TableLogic
    @JSONField(serialize=false)
    @ApiModelProperty(hidden = true)
    protected Integer deleteFlag;
    
    /** 模糊检索 */
    @JSONField(serialize = false)
    @TableField(exist = false)
    @ApiModelProperty(hidden = true)
    protected String searchValue;


    /**
     * 搜索条件
     */
    @Getter
    @TableField(exist =  false)
    @JSONField(serialize = false, deserialize = false)
    @ApiModelProperty(hidden = true)
    public QueryWrapper<T> queryWrapper = new QueryWrapper<>();

    /**
     * sql 过滤条件，会被原样拼进 WHERE 子句，只能由服务端代码设置。
     * 禁止从请求绑定：查询参数由 DataBinderSecurityAdvice 挡住，JSON 请求体由 deserialize = false 挡住。
     */
    @JSONField(serialize = false, deserialize = false)
    @TableField(exist =  false )
    @ApiModelProperty(hidden = true)
    private String sqlFilter;

    /**
     * 插入之前操作
     * @version 1.0  by wuhao at 2019/6/24
     */
    public void perInsert(){
        if (this.getStatus() == null) {
            this.setStatus(STATUS_NORMAL);
        }
    }

    /**
     * 更新之前操作
     */
    public void perUpdate(){
    }

    public Integer getDeleteFlag() {
        return deleteFlag;
    }

    public Long getId() {
        return id;
    }

    public Long getCreateBy() {
        return createBy;
    }

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date getCreateTime() {
        return createTime;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date getUpdateTime() {
        return updateTime;
    }

    public String getStatus() {
        return this.status;
    }

    public String getSqlFilter() {
        return sqlFilter;
    }

    public String getSearchValue() {
        return searchValue;
    }

}
