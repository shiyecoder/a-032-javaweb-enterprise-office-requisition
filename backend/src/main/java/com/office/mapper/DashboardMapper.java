package com.office.mapper;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计数据访问接口
 * 提供首页仪表盘所需的各项统计数据查询方法
 */
public interface DashboardMapper {

    /**
     * 统计系统用户总数
     * @return 用户总数
     */
    int countUser();

    /**
     * 统计办公用品总数
     * @return 办公用品总数
     */
    int countSupply();

    /**
     * 统计申领记录总数
     * @return 申领记录总数
     */
    int countApply();

    /**
     * 统计部门总数
     * @return 部门总数
     */
    int countDepartment();
}
