package com.office.mapper;

import com.office.entity.SupplyApply;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 办公用品申领数据访问接口
 * 提供办公用品申领记录的增删改查、审批流程、统计分析等数据库操作方法
 */
public interface SupplyApplyMapper {

    /**
     * 条件查询申领记录列表
     * @param userId 申领人用户ID（可为空，普通用户查看自己的申领记录时传入）
     * @param supplyName 用品名称（模糊查询，可为空）
     * @param status 申领状态（可为空：0-待审批，1-已通过，2-已驳回，3-已发放）
     * @param userName 申领人姓名（模糊查询，可为空，管理员筛选用）
     * @param deptId 部门ID（可为空，按部门筛选）
     * @return 符合条件的申领记录列表
     */
    List<SupplyApply> selectList(@Param("userId") Long userId, @Param("supplyName") String supplyName,
                                 @Param("status") Integer status, @Param("userName") String userName,
                                 @Param("deptId") Long deptId);

    /**
     * 根据主键ID查询申领记录详情
     * @param id 申领记录ID
     * @return 申领记录实体对象，不存在则返回null
     */
    SupplyApply selectById(Long id);

    /**
     * 新增申领记录
     * @param apply 申领记录实体对象
     * @return 影响的行数
     */
    int insert(SupplyApply apply);

    /**
     * 更新申领记录信息（包括审批操作）
     * @param apply 申领记录实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SupplyApply apply);

    /**
     * 根据主键ID删除申领记录
     * @param id 申领记录ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 根据用户ID查询该用户的所有申领记录
     * @param userId 用户ID
     * @return 该用户的申领记录列表
     */
    List<SupplyApply> selectByUserId(Long userId);

    /**
     * 按状态统计申领记录数量
     * @param status 申领状态（0-待审批，1-已通过，2-已驳回，3-已发放）
     * @return 指定状态的申领记录数量
     */
    int countByStatus(Integer status);

    /**
     * 查询月度申领趋势统计数据
     * 按月份统计申领数量，用于仪表盘趋势图展示
     * @return 包含月份和申领数量的Map列表
     */
    List<Map<String, Object>> selectMonthlyTrend();

    /**
     * 查询各部门申领分布统计数据
     * 按部门统计申领数量，用于仪表盘饼图展示
     * @return 包含部门名称和申领数量的Map列表
     */
    List<Map<String, Object>> selectDeptDistribution();

    /**
     * 查询各状态申领分布统计数据
     * 按审批状态统计申领数量，用于仪表盘展示
     * @return 包含状态名称和申领数量的Map列表
     */
    List<Map<String, Object>> selectStatusDistribution();

    /**
     * 查询当前最大申领记录ID
     * 用于生成申领单编号
     * @return 最大ID值，无记录时返回null
     */
    Long selectMaxId();

    /**
     * 根据用户ID查询已发放的申领记录
     * 用于用户查看可归还的办公用品列表
     * @param userId 用户ID
     * @return 已发放状态的申领记录列表
     */
    List<SupplyApply> selectDeliveredByUserId(Long userId);
}
