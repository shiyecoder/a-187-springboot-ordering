package com.ordering.mapper;

import com.ordering.entity.UserBalanceLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户余额流水Mapper
 */
@Mapper
public interface UserBalanceLogMapper {

    /** 插入一条流水 */
    int insert(UserBalanceLog log);

    /** 按用户ID分页查询流水（按时间倒序） */
    List<UserBalanceLog> findByUserId(@Param("userId") Long userId);
}
