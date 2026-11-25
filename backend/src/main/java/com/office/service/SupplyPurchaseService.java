package com.office.service;

import com.office.entity.SupplyPurchase;
import com.office.util.PageResult;
import java.util.List;
import java.util.Map;

/**
 * 办公用品采购管理服务接口
 * 提供采购单的创建、审批、入库等业务操作
 * 采购状态流转：待审批(0) -> 审批通过(1)/审批驳回(2) -> 已入库(3)
 *
 * @author office
 */
public interface SupplyPurchaseService {

    /**
     * 分页查询采购记录列表
     *
     * @param supplyName 用品名称（模糊查询条件，可为空）
     * @param status     采购状态（0-待审批，1-已通过，2-已驳回，3-已入库，可为空）
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String supplyName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询采购记录详情
     *
     * @param id 采购记录ID
     * @return 采购记录实体对象
     */
    SupplyPurchase findById(Long id);

    /**
     * 新增采购单
     * 自动生成采购单号（格式：CG+序列号），初始状态为待审批(0)
     *
     * @param purchase 采购记录实体对象
     */
    void add(SupplyPurchase purchase);

    /**
     * 修改采购单信息
     *
     * @param purchase 采购记录实体对象
     */
    void update(SupplyPurchase purchase);

    /**
     * 根据ID删除采购单
     *
     * @param id 采购记录ID
     */
    void delete(Long id);

    /**
     * 审批采购单
     * 管理员审批通过或驳回采购申请
     *
     * @param id            采购记录ID
     * @param approveUserId 审批人ID
     * @param status        审批结果（1-通过，2-驳回）
     * @param approveRemark 审批意见
     */
    void approve(Long id, Long approveUserId, Integer status, String approveRemark);

    /**
     * 采购入库
     * 审批通过后，将采购的用品入库，同时增加库存数量
     *
     * @param id 采购记录ID
     */
    void storage(Long id);

    /**
     * 获取月度采购金额统计数据（折线图/柱状图数据）
     * 用于仪表盘统计展示
     *
     * @return 月份和采购金额的Map列表
     */
    List<Map<String, Object>> getMonthlyAmount();
}
