package com.ordering.mapper;

import com.ordering.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 投诉Mapper接口
 * 负责投诉表（complaint）的数据库操作
 * 包含投诉信息的增删改查，支持按用户、商家、类型、状态等维度筛选
 */
@Mapper
public interface ComplaintMapper {

    /**
     * 根据投诉ID查询投诉信息
     * 关联查询sys_user、merchant和orders获取用户名、商家名称、订单编号
     *
     * @param id 投诉ID
     * @return 投诉信息（包含关联字段），不存在则返回null
     */
    Complaint findById(Long id);

    /**
     * 条件查询投诉列表
     * 支持按用户ID、商家ID、投诉类型、处理状态进行筛选
     *
     * @param userId     投诉用户ID（精确匹配，可为null）
     * @param merchantId 被投诉商家ID（精确匹配，可为null）
     * @param type       投诉类型（精确匹配，可为null）
     * @param status     处理状态（精确匹配，可为null）
     * @return 符合条件的投诉列表
     */
    List<Complaint> findList(@Param("userId") Long userId,
                             @Param("merchantId") Long merchantId,
                             @Param("type") Integer type,
                             @Param("status") Integer status);

    /**
     * 新增投诉
     *
     * @param complaint 投诉信息
     * @return 影响行数
     */
    int insert(Complaint complaint);

    /**
     * 更新投诉信息（包含回复处理结果等）
     * 仅更新非null字段
     *
     * @param complaint 投诉信息
     * @return 影响行数
     */
    int update(Complaint complaint);

    /**
     * 根据ID删除投诉
     *
     * @param id 投诉ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
