package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 办公用品分类实体类
 * 对应数据库表: supply_category
 */
public class SupplyCategory implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String categoryName;
    /** 分类图片 */
    private String categoryImage;
    /** 排序 */
    private Integer sortOrder;
    /** 状态(1正常 0停用) */
    private Integer status;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryImage() { return categoryImage; }
    public void setCategoryImage(String categoryImage) { this.categoryImage = categoryImage; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
