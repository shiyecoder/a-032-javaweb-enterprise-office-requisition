package com.office.service.impl;

import com.office.mapper.DashboardMapper;
import com.office.mapper.SupplyApplyMapper;
import com.office.mapper.SupplyMapper;
import com.office.mapper.SupplyPurchaseMapper;
import com.office.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘（首页）数据统计服务实现类
 * 聚合系统各模块的统计数据，为前端仪表盘页面提供完整的数据支撑
 * 包括基础数量统计、图表数据、预警信息等
 *
 * @author office
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    /** 注入仪表盘专用数据访问层Mapper（提供基础数量统计） */
    @Autowired
    private DashboardMapper dashboardMapper;

    /** 注入办公用品数据访问层Mapper（提供库存相关统计） */
    @Autowired
    private SupplyMapper supplyMapper;

    /** 注入申领记录数据访问层Mapper（提供申领相关统计） */
    @Autowired
    private SupplyApplyMapper applyMapper;

    /** 注入采购记录数据访问层Mapper（提供采购相关统计） */
    @Autowired
    private SupplyPurchaseMapper purchaseMapper;

    /**
     * 获取仪表盘所有统计数据
     * 从多个Mapper中聚合查询各类统计数据，统一封装后返回
     * 数据包括：
     * 1. 基础数量统计（用户数、用品数、申领数、部门数）
     * 2. 库存TOP10用品列表（用于柱状图展示）
     * 3. 月度申领趋势（用于折线图展示）
     * 4. 部门申领分布（用于饼图展示）
     * 5. 申领状态分布（用于饼图展示）
     * 6. 分类库存统计（用于饼图展示）
     * 7. 月度采购金额（用于折线图/柱状图展示）
     * 8. 库存预警列表（低库存提醒）
     *
     * @return 包含所有统计数据的Map对象
     */
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        // ========== 基础数量统计 ==========
        // 查询系统用户总数
        result.put("userCount", dashboardMapper.countUser());
        // 查询办公用品总数
        result.put("supplyCount", dashboardMapper.countSupply());
        // 查询申领记录总数
        result.put("applyCount", dashboardMapper.countApply());
        // 查询部门总数
        result.put("deptCount", dashboardMapper.countDepartment());

        // ========== 图表统计数据 ==========
        // 库存数量前10的用品（柱状图/条形图数据）
        result.put("stockTop10", supplyMapper.selectStockTop10());
        // 月度申领趋势统计（折线图数据）
        result.put("monthlyTrend", applyMapper.selectMonthlyTrend());
        // 各部门申领数量分布（饼图数据）
        result.put("deptDistribution", applyMapper.selectDeptDistribution());
        // 申领状态分布统计（饼图数据）
        result.put("statusDistribution", applyMapper.selectStatusDistribution());
        // 各分类库存数量统计（饼图数据）
        result.put("categoryStock", supplyMapper.selectCategoryStock());
        // 月度采购金额统计（折线图/柱状图数据）
        result.put("monthlyAmount", purchaseMapper.selectMonthlyAmount());

        // ========== 预警信息 ==========
        // 库存预警用品列表（库存低于预警阈值的用品）
        result.put("warningList", supplyMapper.selectWarningList());

        return result;
    }
}
