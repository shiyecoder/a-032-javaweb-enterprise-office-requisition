package com.office.service;

import java.util.Map;

/**
 * 仪表盘（首页）数据统计服务接口
 * 提供系统首页所需的各项统计数据查询
 * 包括用户总数、用品总数、申领总数、部门总数等基础统计
 * 以及库存TOP10、月度趋势、部门分布等图表数据
 *
 * @author office
 */
public interface DashboardService {

    /**
     * 获取仪表盘所有统计数据
     * 返回的Map中包含以下数据项：
     * - userCount：系统用户总数
     * - supplyCount：办公用品总数
     * - applyCount：申领记录总数
     * - deptCount：部门总数
     * - stockTop10：库存数量前10的用品列表（柱状图数据）
     * - monthlyTrend：月度申领趋势数据（折线图数据）
     * - deptDistribution：各部门申领分布数据（饼图数据）
     * - statusDistribution：申领状态分布数据（饼图数据）
     * - categoryStock：各分类库存数据（饼图数据）
     * - monthlyAmount：月度采购金额数据（折线图/柱状图数据）
     * - warningList：库存预警用品列表
     *
     * @return 包含所有统计数据的Map对象
     */
    Map<String, Object> getStatistics();
}
