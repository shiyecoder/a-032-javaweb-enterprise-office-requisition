package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 归还记录实体类
 * 对应数据库表: supply_return
 */
public class SupplyReturn implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 归还ID */
    private Long id;
    /** 归还编号 */
    private String returnNo;
    /** 归还人ID */
    private Long userId;
    /** 用品ID */
    private Long supplyId;
    /** 原申领ID */
    private Long applyId;
    /** 归还数量 */
    private Integer returnCount;
    /** 归还原因 */
    private String returnReason;
    /** 状态(0待确认 1已确认) */
    private Integer status;
    /** 确认人ID */
    private Long confirmUserId;
    /** 确认时间 */
    private Date confirmTime;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 扩展字段 =====
    /** 归还人姓名 */
    private String userName;
    /** 用品名称 */
    private String supplyName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReturnNo() { return returnNo; }
    public void setReturnNo(String returnNo) { this.returnNo = returnNo; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSupplyId() { return supplyId; }
    public void setSupplyId(Long supplyId) { this.supplyId = supplyId; }
    public Long getApplyId() { return applyId; }
    public void setApplyId(Long applyId) { this.applyId = applyId; }
    public Integer getReturnCount() { return returnCount; }
    public void setReturnCount(Integer returnCount) { this.returnCount = returnCount; }
    public String getReturnReason() { return returnReason; }
    public void setReturnReason(String returnReason) { this.returnReason = returnReason; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getConfirmUserId() { return confirmUserId; }
    public void setConfirmUserId(Long confirmUserId) { this.confirmUserId = confirmUserId; }
    public Date getConfirmTime() { return confirmTime; }
    public void setConfirmTime(Date confirmTime) { this.confirmTime = confirmTime; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }
}
