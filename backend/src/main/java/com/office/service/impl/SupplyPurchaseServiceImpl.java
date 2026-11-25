package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SupplyPurchase;
import com.office.mapper.SupplyMapper;
import com.office.mapper.SupplyPurchaseMapper;
import com.office.service.SupplyPurchaseService;
import com.office.util.DateUtil;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 办公用品采购管理服务实现类
 * 实现采购单的完整生命周期管理：创建 -> 审批 -> 入库
 * 状态流转：待审批(0) -> 审批通过(1)/审批驳回(2) -> 已入库(3)
 *
 * @author office
 */
@Service
public class SupplyPurchaseServiceImpl implements SupplyPurchaseService {

    /** 注入采购记录数据访问层Mapper */
    @Autowired
    private SupplyPurchaseMapper purchaseMapper;

    /** 注入办公用品数据访问层Mapper（用于入库时更新库存） */
    @Autowired
    private SupplyMapper supplyMapper;

    /**
     * 分页查询采购记录列表
     * 支持按用品名称和采购状态进行筛选
     *
     * @param supplyName 用品名称（模糊查询）
     * @param status     采购状态
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String supplyName, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<SupplyPurchase> list = purchaseMapper.selectList(supplyName, status);
        // 包装分页信息
        PageInfo<SupplyPurchase> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询采购记录详情
     *
     * @param id 采购记录ID
     * @return 采购记录实体对象
     */
    @Override
    public SupplyPurchase findById(Long id) {
        return purchaseMapper.selectById(id);
    }

    /**
     * 新增采购单
     * 自动生成采购单号（格式：CG+日期+序号），初始状态设为待审批(0)
     * 使用@Transactional保证单号生成和数据插入的原子性
     *
     * @param purchase 采购记录实体对象
     */
    @Override
    @Transactional
    public void add(SupplyPurchase purchase) {
        // 查询当前最大ID，用于生成唯一的采购单号
        Long maxId = purchaseMapper.selectMaxId();
        // 生成采购单号，前缀为"CG"（采购的拼音首字母），格式如：CG20260302001
        purchase.setPurchaseNo(DateUtil.generateNo("CG", maxId + 1));
        // 设置初始状态为待审批(0)
        purchase.setStatus(0);
        // 插入采购记录
        purchaseMapper.insert(purchase);
    }

    /**
     * 修改采购单信息
     * 一般只允许在待审批状态下修改
     *
     * @param purchase 采购记录实体对象
     */
    @Override
    public void update(SupplyPurchase purchase) {
        purchaseMapper.update(purchase);
    }

    /**
     * 根据ID删除采购单
     * 一般只允许在待审批状态下删除
     *
     * @param id 采购记录ID
     */
    @Override
    public void delete(Long id) {
        purchaseMapper.deleteById(id);
    }

    /**
     * 审批采购单
     * 管理员对采购申请进行审批，记录审批人、审批时间和审批意见
     * 使用@Transactional确保审批操作的数据一致性
     *
     * @param id            采购记录ID
     * @param approveUserId 审批人用户ID
     * @param status        审批结果（1-通过，2-驳回）
     * @param approveRemark 审批意见/备注
     */
    @Override
    @Transactional
    public void approve(Long id, Long approveUserId, Integer status, String approveRemark) {
        // 构建更新对象，只更新审批相关字段
        SupplyPurchase purchase = new SupplyPurchase();
        purchase.setId(id);
        purchase.setApproveUserId(approveUserId);
        purchase.setApproveRemark(approveRemark);
        purchase.setApproveTime(new Date()); // 设置审批时间为当前时间
        purchase.setStatus(status); // 设置审批结果状态
        // 更新采购记录
        purchaseMapper.update(purchase);
    }

    /**
     * 采购入库
     * 审批通过后，仓管员进行入库操作，同时增加对应用品的库存数量
     * 使用@Transactional确保入库状态更新和库存增加在同一事务中
     *
     * @param id 采购记录ID
     */
    @Override
    @Transactional
    public void storage(Long id) {
        // 查询采购记录详情
        SupplyPurchase purchase = purchaseMapper.selectById(id);
        // 校验：只有审批通过(status=1)的采购单才能进行入库操作
        if (purchase != null && purchase.getStatus() == 1) {
            // 构建更新对象，设置入库相关信息
            SupplyPurchase updatePurchase = new SupplyPurchase();
            updatePurchase.setId(id);
            updatePurchase.setStorageTime(new Date()); // 入库时间
            updatePurchase.setStatus(3); // 状态变更为已入库(3)
            // 更新采购记录状态
            purchaseMapper.update(updatePurchase);
            // 增加对应办公用品的库存数量
            supplyMapper.updateStock(purchase.getSupplyId(), purchase.getPurchaseCount());
        }
    }

    /**
     * 获取月度采购金额统计数据
     * 统计近几个月的采购金额变化趋势，用于图表展示
     *
     * @return 月份和采购金额的键值对列表
     */
    @Override
    public List<Map<String, Object>> getMonthlyAmount() {
        return purchaseMapper.selectMonthlyAmount();
    }
}
