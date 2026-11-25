package com.office.service;

import com.office.entity.SupplyReturn;
import com.office.util.PageResult;

/**
 * 办公用品归还管理服务接口
 * 提供归还单的创建、确认等业务操作
 * 归还状态流转：待确认(0) -> 已确认(1)
 *
 * @author office
 */
public interface SupplyReturnService {

    /**
     * 分页查询归还记录列表
     *
     * @param userName   归还人姓名（模糊查询条件，可为空）
     * @param supplyName 用品名称（模糊查询条件，可为空）
     * @param status     归还状态（0-待确认，1-已确认，可为空）
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String userName, String supplyName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询归还记录详情
     *
     * @param id 归还记录ID
     * @return 归还记录实体对象
     */
    SupplyReturn findById(Long id);

    /**
     * 新增归还单
     * 自动生成归还单号（格式：GH+序列号），初始状态为待确认(0)
     *
     * @param supplyReturn 归还记录实体对象
     */
    void add(SupplyReturn supplyReturn);

    /**
     * 确认归还
     * 仓管员确认用品已归还，同时增加对应用品的库存数量
     *
     * @param id            归还记录ID
     * @param confirmUserId 确认人ID
     */
    void confirm(Long id, Long confirmUserId);

    /**
     * 删除归还记录（仅待确认状态可删除）
     *
     * @param id 归还记录ID
     */
    void deleteById(Long id);
}
