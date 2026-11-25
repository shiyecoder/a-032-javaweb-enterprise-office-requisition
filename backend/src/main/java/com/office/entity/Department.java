package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 部门实体类
 * 对应数据库表: department
 */
public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 部门ID */
    private Long id;
    /** 部门名称 */
    private String deptName;
    /** 负责人 */
    private String leader;
    /** 联系电话 */
    private String phone;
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
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getLeader() { return leader; }
    public void setLeader(String leader) { this.leader = leader; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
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
