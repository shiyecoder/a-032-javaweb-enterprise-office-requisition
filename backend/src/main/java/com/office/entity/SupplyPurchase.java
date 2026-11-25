package com.office.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 采购实体类
 * 对应数据库表: supply_purchase
 */
public class SupplyPurchase implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 采购ID */
    private Long id;
    /** 采购编号 */
    private String purchaseNo;
    /** 用品ID */
    private Long supplyId;
    /** 采购数量 */
    private Integer purchaseCount;
    /** 采购单价 */
    private BigDecimal purchasePrice;
    /** 总金额 */
    private BigDecimal totalAmount;
    /** 供应商 */
    private String supplier;
    /** 申请人ID */
    private Long userId;
    /** 状态(0待审批 1已通过 2已驳回 3已入库) */
    private Integer status;
    /** 审批人ID */
    private Long approveUserId;
    /** 审批意见 */
    private String approveRemark;
    /** 审批时间 */
    private Date approveTime;
    /** 入库时间 */
    private Date storageTime;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 扩展字段 =====
    /** 用品名称 */
    private String supplyName;
    /** 申请人姓名 */
    private String userName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPurchaseNo() { return purchaseNo; }
    public void setPurchaseNo(String purchaseNo) { this.purchaseNo = purchaseNo; }
    public Long getSupplyId() { return supplyId; }
    public void setSupplyId(Long supplyId) { this.supplyId = supplyId; }
    public Integer getPurchaseCount() { return purchaseCount; }
    public void setPurchaseCount(Integer purchaseCount) { this.purchaseCount = purchaseCount; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getApproveUserId() { return approveUserId; }
    public void setApproveUserId(Long approveUserId) { this.approveUserId = approveUserId; }
    public String getApproveRemark() { return approveRemark; }
    public void setApproveRemark(String approveRemark) { this.approveRemark = approveRemark; }
    public Date getApproveTime() { return approveTime; }
    public void setApproveTime(Date approveTime) { this.approveTime = approveTime; }
    public Date getStorageTime() { return storageTime; }
    public void setStorageTime(Date storageTime) { this.storageTime = storageTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
