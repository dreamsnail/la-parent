package com.kylin.common.core.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.activerecord.Model;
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

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 创建者ID，新增时由框架自动填充 */
    @TableField(fill = FieldFill.INSERT)
    protected Long createBy;

    /** 创建时间，新增时由框架自动填充 */
    @OrderBy(sort = 2)
    @TableField(fill = FieldFill.INSERT)
    protected Date createTime;

    /** 更新者ID，由框架自动填充，请求中传入无效 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    protected Long updateBy;

    /** 更新时间，由框架自动填充，请求中传入无效 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    protected Date updateTime;

    /** 状态：0 正常，1 停用 */
    @TableField(whereStrategy = FieldStrategy.NOT_NULL)
    protected String status;

    /**
     * 逻辑删除标识：1 正常，-1 已删除
     *
     * @ignore
     */
    @TableLogic
    @JSONField(serialize=false)
    protected Integer deleteFlag;
    
    /** 模糊检索关键字（仅部分列表接口支持，如岗位列表） */
    @JSONField(serialize = false)
    @TableField(exist = false)
    protected String searchValue;


    /**
     * 搜索条件，只能由服务端代码构造
     *
     * @ignore
     */
    @Getter
    @TableField(exist =  false)
    @JSONField(serialize = false, deserialize = false)
    public QueryWrapper<T> queryWrapper = new QueryWrapper<>();

    /**
     * sql 过滤条件，会被原样拼进 WHERE 子句，只能由服务端代码设置。
     * 禁止从请求绑定：查询参数由 DataBinderSecurityAdvice 挡住，JSON 请求体由 deserialize = false 挡住。
     *
     * @ignore
     */
    @JSONField(serialize = false, deserialize = false)
    @TableField(exist =  false )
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
