package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SupplyReturn;
import com.office.mapper.SupplyMapper;
import com.office.mapper.SupplyReturnMapper;
import com.office.service.SupplyReturnService;
import com.office.util.DateUtil;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 办公用品归还管理服务实现类
 * 实现归还单的创建和确认等业务逻辑
 * 归还状态流转：待确认(0) -> 已确认(1)
 * 确认归还时会自动增加对应用品的库存数量
 *
 * @author office
 */
@Service
public class SupplyReturnServiceImpl implements SupplyReturnService {

    /** 注入归还记录数据访问层Mapper */
    @Autowired
    private SupplyReturnMapper returnMapper;

    /** 注入办公用品数据访问层Mapper（用于确认归还时更新库存） */
    @Autowired
    private SupplyMapper supplyMapper;

    /**
     * 分页查询归还记录列表
     * 支持按归还人姓名、用品名称和归还状态进行筛选
     *
     * @param userName   归还人姓名（模糊查询）
     * @param supplyName 用品名称（模糊查询）
     * @param status     归还状态
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String userName, String supplyName, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<SupplyReturn> list = returnMapper.selectList(userName, supplyName, status);
        // 包装分页信息
        PageInfo<SupplyReturn> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询归还记录详情
     *
     * @param id 归还记录ID
     * @return 归还记录实体对象
     */
    @Override
    public SupplyReturn findById(Long id) {
        return returnMapper.selectById(id);
    }

    /**
     * 新增归还单
     * 自动生成归还单号（格式：GH+日期+序号），初始状态设为待确认(0)
     * 使用@Transactional保证单号生成和数据插入的原子性
     *
     * @param supplyReturn 归还记录实体对象
     */
    @Override
    @Transactional
    public void add(SupplyReturn supplyReturn) {
        // 查询当前最大ID，用于生成唯一的归还单号
        Long maxId = returnMapper.selectMaxId();
        // 生成归还单号，前缀为"GH"（归还的拼音首字母），格式如：GH20260302001
        supplyReturn.setReturnNo(DateUtil.generateNo("GH", maxId + 1));
        // 设置初始状态为待确认(0)
        supplyReturn.setStatus(0);
        // 插入归还记录
        returnMapper.insert(supplyReturn);
    }

    /**
     * 确认归还
     * 仓管员确认用品已归还入库，同时增加对应用品的库存数量
     * 操作流程：
     * 1. 查询归还记录详情
     * 2. 校验归还记录状态是否为待确认(0)
     * 3. 更新归还记录状态为已确认(1)，记录确认人和确认时间
     * 4. 增加对应用品的库存数量
     * 使用@Transactional确保状态更新和库存增加在同一事务中
     *
     * @param id            归还记录ID
     * @param confirmUserId 确认人用户ID
     */
    @Override
    @Transactional
    public void confirm(Long id, Long confirmUserId) {
        // 查询归还记录详情
        SupplyReturn sr = returnMapper.selectById(id);
        // 校验：只有待确认(status=0)的归还记录才能进行确认操作
        if (sr != null && sr.getStatus() == 0) {
            // 构建更新对象，设置确认相关信息
            SupplyReturn updateReturn = new SupplyReturn();
            updateReturn.setId(id);
            updateReturn.setConfirmUserId(confirmUserId); // 确认人
            updateReturn.setConfirmTime(new Date()); // 确认时间
            updateReturn.setStatus(1); // 状态变更为已确认(1)
            // 更新归还记录状态
            returnMapper.update(updateReturn);
            // 增加对应办公用品的库存数量（归还数量作为正数传入）
            supplyMapper.updateStock(sr.getSupplyId(), sr.getReturnCount());
        }
    }

    /**
     * 删除归还记录（仅待确认状态可删除）
     *
     * @param id 归还记录ID
     */
    @Override
    @Transactional
    public void deleteById(Long id) {
        SupplyReturn sr = returnMapper.selectById(id);
        if (sr != null && sr.getStatus() == 0) {
            returnMapper.deleteById(id);
        }
    }
}
