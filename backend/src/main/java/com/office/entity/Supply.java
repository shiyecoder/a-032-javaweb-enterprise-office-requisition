package com.office.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 办公用品实体类
 * 对应数据库表: supply
 */
public class Supply implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用品ID */
    private Long id;
    /** 用品名称 */
    private String supplyName;
    /** 分类ID */
    private Long categoryId;
    /** 用品图片 */
    private String supplyImage;
    /** 规格型号 */
    private String spec;
    /** 单位 */
    private String unit;
    /** 单价 */
    private BigDecimal price;
    /** 库存数量 */
    private Integer stock;
    /** 库存预警值 */
    private Integer stockWarning;
    /** 状态(1正常 0停用) */
    private Integer status;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 扩展字段 =====
    /** 分类名称 */
    private String categoryName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getSupplyImage() { return supplyImage; }
    public void setSupplyImage(String supplyImage) { this.supplyImage = supplyImage; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStockWarning() { return stockWarning; }
    public void setStockWarning(Integer stockWarning) { this.stockWarning = stockWarning; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
