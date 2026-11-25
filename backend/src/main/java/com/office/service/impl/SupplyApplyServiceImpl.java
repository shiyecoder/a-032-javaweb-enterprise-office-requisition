package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SupplyApply;
import com.office.mapper.SupplyApplyMapper;
import com.office.mapper.SupplyMapper;
import com.office.service.SupplyApplyService;
import com.office.util.DateUtil;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 办公用品申领管理服务实现类
 * 实现申领单的完整生命周期管理：创建 -> 审批 -> 发放 -> 归还
 * 状态流转：待审批(0) -> 审批通过(1)/审批驳回(2) -> 已发放(3) / 已取消(4)
 *
 * @author office
 */
@Service
public class SupplyApplyServiceImpl implements SupplyApplyService {

    /** 注入申领记录数据访问层Mapper */
    @Autowired
    private SupplyApplyMapper applyMapper;

    /** 注入办公用品数据访问层Mapper（用于更新库存） */
    @Autowired
    private SupplyMapper supplyMapper;

    /**
     * 分页查询申领记录列表
     * 支持按申领人ID、用品名称、状态、申领人姓名、部门等条件组合查询
     *
     * @param userId     申领人ID（普通用户传入自己的ID查看自己的记录）
     * @param supplyName 用品名称（模糊查询）
     * @param status     申领状态
     * @param userName   申领人姓名（模糊查询）
     * @param deptId     部门ID
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(Long userId, String supplyName, Integer status, String userName, Long deptId, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行多条件查询
        List<SupplyApply> list = applyMapper.selectList(userId, supplyName, status, userName, deptId);
        // 包装分页信息
        PageInfo<SupplyApply> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询申领记录详情
     *
     * @param id 申领记录ID
     * @return 申领记录实体对象
     */
    @Override
    public SupplyApply findById(Long id) {
        return applyMapper.selectById(id);
    }

    /**
     * 新增申领单
     * 自动生成申领单号（格式：SL+日期+序号），初始状态设为待审批(0)
     * 使用@Transactional保证单号生成和数据插入的原子性
     *
     * @param apply 申领记录实体对象
     */
    @Override
    @Transactional
    public void add(SupplyApply apply) {
        // 查询当前最大ID，用于生成唯一的申领单号
        Long maxId = applyMapper.selectMaxId();
        // 生成申领单号，前缀为"SL"（申领的拼音首字母），格式如：SL20260302001
        apply.setApplyNo(DateUtil.generateNo("SL", maxId + 1));
        // 设置初始状态为待审批(0)
        apply.setStatus(0);
        // 插入申领记录
        applyMapper.insert(apply);
    }

    /**
     * 审批申领单
     * 管理员对申领申请进行审批，记录审批人、审批时间和审批意见
     * 使用@Transactional确保审批操作的数据一致性
     *
     * @param id            申领记录ID
     * @param approveUserId 审批人用户ID
     * @param status        审批结果（1-通过，2-驳回）
     * @param approveRemark 审批意见/备注
     */
    @Override
    @Transactional
    public void approve(Long id, Long approveUserId, Integer status, String approveRemark) {
        // 构建更新对象，只更新审批相关字段
        SupplyApply apply = new SupplyApply();
        apply.setId(id);
        apply.setApproveUserId(approveUserId);
        apply.setApproveRemark(approveRemark);
        apply.setApproveTime(new Date()); // 设置审批时间为当前时间
        apply.setStatus(status); // 设置审批结果状态
        // 更新申领记录
        applyMapper.update(apply);
    }

    /**
     * 发放办公用品
     * 审批通过后，仓管员进行用品发放操作
     * 发放时同时扣减对应用品的库存数量
     * 使用@Transactional确保发放状态更新和库存扣减在同一事务中
     *
     * @param id            申领记录ID
     * @param deliverUserId 发放人用户ID
     */
    @Override
    @Transactional
    public void deliver(Long id, Long deliverUserId) {
        // 查询申领记录详情
        SupplyApply apply = applyMapper.selectById(id);
        // 校验：只有审批通过(status=1)的申请才能进行发放操作
        if (apply != null && apply.getStatus() == 1) {
            // 构建更新对象，设置发放相关信息
            SupplyApply updateApply = new SupplyApply();
            updateApply.setId(id);
            updateApply.setDeliverUserId(deliverUserId); // 发放人
            updateApply.setDeliverTime(new Date()); // 发放时间
            updateApply.setStatus(3); // 状态变更为已发放(3)
            // 更新申领记录状态
            applyMapper.update(updateApply);
            // 扣减对应办公用品的库存（传入负数进行扣减）
            supplyMapper.updateStock(apply.getSupplyId(), -apply.getApplyCount());
        }
    }

    /**
     * 取消申领单
     * 申领人可在审批前取消自己提交的申领申请
     *
     * @param id 申领记录ID
     */
    @Override
    public void cancel(Long id) {
        // 构建更新对象，只更改状态为已取消(4)
        SupplyApply apply = new SupplyApply();
        apply.setId(id);
        apply.setStatus(4); // 状态变更为已取消(4)
        applyMapper.update(apply);
    }

    /**
     * 获取月度申领趋势数据
     * 统计近几个月的申领数量变化趋势，用于折线图展示
     *
     * @return 月份和申领数量的键值对列表
     */
    @Override
    public List<Map<String, Object>> getMonthlyTrend() {
        return applyMapper.selectMonthlyTrend();
    }

    /**
     * 获取各部门申领分布数据
     * 统计各部门的申领数量占比，用于饼图展示
     *
     * @return 部门名称和申领数量的键值对列表
     */
    @Override
    public List<Map<String, Object>> getDeptDistribution() {
        return applyMapper.selectDeptDistribution();
    }

    /**
     * 获取申领状态分布数据
     * 统计各状态的申领记录数量，用于饼图展示
     *
     * @return 状态名称和记录数量的键值对列表
     */
    @Override
    public List<Map<String, Object>> getStatusDistribution() {
        return applyMapper.selectStatusDistribution();
    }

    /**
     * 查询指定用户已发放（已领取）的申领记录
     * 用于创建归还单时选择要归还的用品来源
     *
     * @param userId 用户ID
     * @return 已发放的申领记录列表
     */
    @Override
    public List<SupplyApply> findDeliveredByUserId(Long userId) {
        return applyMapper.selectDeliveredByUserId(userId);
    }
}
