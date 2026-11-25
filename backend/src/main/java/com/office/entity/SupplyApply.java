package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 申领申请实体类
 * 对应数据库表: supply_apply
 */
public class SupplyApply implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 申领ID */
    private Long id;
    /** 申领编号 */
    private String applyNo;
    /** 申领人ID */
    private Long userId;
    /** 用品ID */
    private Long supplyId;
    /** 申领数量 */
    private Integer applyCount;
    /** 申领原因 */
    private String applyReason;
    /** 状态(0待审批 1已通过 2已驳回 3已发放 4已撤销) */
    private Integer status;
    /** 审批人ID */
    private Long approveUserId;
    /** 审批意见 */
    private String approveRemark;
    /** 审批时间 */
    private Date approveTime;
    /** 发放人ID */
    private Long deliverUserId;
    /** 发放时间 */
    private Date deliverTime;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 扩展字段 =====
    /** 申领人姓名 */
    private String userName;
    /** 用品名称 */
    private String supplyName;
    /** 部门名称 */
    private String deptName;
    /** 审批人姓名 */
    private String approveUserName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getApplyNo() { return applyNo; }
    public void setApplyNo(String applyNo) { this.applyNo = applyNo; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSupplyId() { return supplyId; }
    public void setSupplyId(Long supplyId) { this.supplyId = supplyId; }
    public Integer getApplyCount() { return applyCount; }
    public void setApplyCount(Integer applyCount) { this.applyCount = applyCount; }
    public String getApplyReason() { return applyReason; }
    public void setApplyReason(String applyReason) { this.applyReason = applyReason; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getApproveUserId() { return approveUserId; }
    public void setApproveUserId(Long approveUserId) { this.approveUserId = approveUserId; }
    public String getApproveRemark() { return approveRemark; }
    public void setApproveRemark(String approveRemark) { this.approveRemark = approveRemark; }
    public Date getApproveTime() { return approveTime; }
    public void setApproveTime(Date approveTime) { this.approveTime = approveTime; }
    public Long getDeliverUserId() { return deliverUserId; }
    public void setDeliverUserId(Long deliverUserId) { this.deliverUserId = deliverUserId; }
    public Date getDeliverTime() { return deliverTime; }
    public void setDeliverTime(Date deliverTime) { this.deliverTime = deliverTime; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getApproveUserName() { return approveUserName; }
    public void setApproveUserName(String approveUserName) { this.approveUserName = approveUserName; }
}
