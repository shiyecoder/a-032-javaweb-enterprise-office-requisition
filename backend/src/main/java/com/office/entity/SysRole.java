package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 角色实体类
 * 对应数据库表: sys_role
 */
public class SysRole implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 角色ID */
    private Long id;
    /** 角色名称 */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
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
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getRoleKey() { return roleKey; }
    public void setRoleKey(String roleKey) { this.roleKey = roleKey; }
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
