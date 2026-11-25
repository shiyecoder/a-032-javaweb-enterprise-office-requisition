package com.office.service;

import com.office.entity.SupplyApply;
import com.office.util.PageResult;
import java.util.List;
import java.util.Map;

/**
 * 办公用品申领管理服务接口
 * 提供申领单的创建、审批、发放、取消等业务操作
 * 申领状态流转：待审批(0) -> 审批通过(1)/审批驳回(2) -> 已发放(3) / 已取消(4)
 *
 * @author office
 */
public interface SupplyApplyService {

    /**
     * 分页查询申领记录列表
     * 支持多条件组合查询
     *
     * @param userId     申领人ID（普通用户查看自己的申领记录时传入）
     * @param supplyName 用品名称（模糊查询条件，可为空）
     * @param status     申领状态（0-待审批，1-已通过，2-已驳回，3-已发放，4-已取消，可为空）
     * @param userName   申领人姓名（模糊查询条件，可为空）
     * @param deptId     部门ID（精确查询条件，可为空）
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(Long userId, String supplyName, Integer status, String userName, Long deptId, int pageNum, int pageSize);

    /**
     * 根据ID查询申领记录详情
     *
     * @param id 申领记录ID
     * @return 申领记录实体对象
     */
    SupplyApply findById(Long id);

    /**
     * 新增申领单
     * 自动生成申领单号（格式：SL+序列号），初始状态为待审批(0)
     *
     * @param apply 申领记录实体对象
     */
    void add(SupplyApply apply);

    /**
     * 审批申领单
     * 管理员审批通过或驳回申领申请
     *
     * @param id            申领记录ID
     * @param approveUserId 审批人ID
     * @param status        审批结果（1-通过，2-驳回）
     * @param approveRemark 审批意见
     */
    void approve(Long id, Long approveUserId, Integer status, String approveRemark);

    /**
     * 发放办公用品
     * 审批通过后，仓管员进行用品发放，同时扣减库存
     *
     * @param id            申领记录ID
     * @param deliverUserId 发放人ID
     */
    void deliver(Long id, Long deliverUserId);

    /**
     * 取消申领单
     * 申领人可在审批前取消自己的申领申请
     *
     * @param id 申领记录ID
     */
    void cancel(Long id);

    /**
     * 获取月度申领趋势数据（折线图数据）
     * 用于仪表盘统计展示
     *
     * @return 月份和申领数量的Map列表
     */
    List<Map<String, Object>> getMonthlyTrend();

    /**
     * 获取各部门申领分布数据（饼图数据）
     * 用于仪表盘统计展示
     *
     * @return 部门名称和申领数量的Map列表
     */
    List<Map<String, Object>> getDeptDistribution();

    /**
     * 获取申领状态分布数据（饼图数据）
     * 用于仪表盘统计展示
     *
     * @return 状态名称和记录数量的Map列表
     */
    List<Map<String, Object>> getStatusDistribution();

    /**
     * 查询指定用户已发放（已领取）的申领记录
     * 用于归还用品时选择要归还的用品
     *
     * @param userId 用户ID
     * @return 已发放的申领记录列表
     */
    List<SupplyApply> findDeliveredByUserId(Long userId);
}
