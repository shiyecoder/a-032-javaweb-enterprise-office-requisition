package com.office.mapper;

import com.office.entity.SupplyPurchase;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 办公用品采购数据访问接口
 * 提供办公用品采购记录的增删改查、统计分析等数据库操作方法
 */
public interface SupplyPurchaseMapper {

    /**
     * 条件查询采购记录列表
     * @param supplyName 用品名称（模糊查询，可为空）
     * @param status 采购状态（可为空：0-待审批，1-已通过，2-已驳回，3-已入库）
     * @return 符合条件的采购记录列表
     */
    List<SupplyPurchase> selectList(@Param("supplyName") String supplyName, @Param("status") Integer status);

    /**
     * 根据主键ID查询采购记录详情
     * @param id 采购记录ID
     * @return 采购记录实体对象，不存在则返回null
     */
    SupplyPurchase selectById(Long id);

    /**
     * 新增采购记录
     * @param purchase 采购记录实体对象
     * @return 影响的行数
     */
    int insert(SupplyPurchase purchase);

    /**
     * 更新采购记录信息（包括审批操作和入库确认）
     * @param purchase 采购记录实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SupplyPurchase purchase);

    /**
     * 根据主键ID删除采购记录
     * @param id 采购记录ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询当前最大采购记录ID
     * 用于生成采购单编号
     * @return 最大ID值，无记录时返回null
     */
    Long selectMaxId();

    /**
     * 查询月度采购金额统计数据
     * 按月份统计采购总金额，用于仪表盘趋势图展示
     * @return 包含月份和采购金额的Map列表
     */
    List<Map<String, Object>> selectMonthlyAmount();
}
