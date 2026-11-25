package com.office.mapper;

import com.office.entity.SupplyReturn;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 办公用品归还数据访问接口
 * 提供办公用品归还记录的增删改查等数据库操作方法
 */
public interface SupplyReturnMapper {

    /**
     * 条件查询归还记录列表
     * @param userName 归还人姓名（模糊查询，可为空）
     * @param supplyName 用品名称（模糊查询，可为空）
     * @param status 归还状态（可为空：0-待确认，1-已确认）
     * @return 符合条件的归还记录列表
     */
    List<SupplyReturn> selectList(@Param("userName") String userName, @Param("supplyName") String supplyName,
                                  @Param("status") Integer status);

    /**
     * 根据主键ID查询归还记录详情
     * @param id 归还记录ID
     * @return 归还记录实体对象，不存在则返回null
     */
    SupplyReturn selectById(Long id);

    /**
     * 新增归还记录
     * @param supplyReturn 归还记录实体对象
     * @return 影响的行数
     */
    int insert(SupplyReturn supplyReturn);

    /**
     * 更新归还记录信息（包括确认归还操作）
     * @param supplyReturn 归还记录实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SupplyReturn supplyReturn);

    /**
     * 根据主键ID删除归还记录
     * @param id 归还记录ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询当前最大归还记录ID
     * 用于生成归还单编号
     * @return 最大ID值，无记录时返回null
     */
    Long selectMaxId();
}
