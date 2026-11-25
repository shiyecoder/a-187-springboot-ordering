package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Complaint;

/**
 * 投诉服务接口
 * 提供用户投诉管理的业务逻辑操作，包括投诉的提交、查询、处理和删除功能
 */
public interface ComplaintService {

    /**
     * 根据ID查询投诉详情
     *
     * @param id 投诉ID
     * @return 投诉信息，不存在则返回null
     */
    Complaint findById(Long id);

    /**
     * 分页条件查询投诉列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param userId     投诉用户ID（可为null）
     * @param merchantId 被投诉商家ID（可为null）
     * @param type       投诉类型（可为null）
     * @param status     处理状态（可为null）
     * @return 分页查询结果
     */
    PageResult<Complaint> findList(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer type, Integer status);

    /**
     * 提交投诉
     * 用户对商家或订单进行投诉
     *
     * @param complaint 投诉信息（需包含userId、merchantId、type、content）
     */
    void save(Complaint complaint);

    /**
     * 处理投诉
     * 管理员对投诉进行回复和处理
     *
     * @param id    投诉ID
     * @param reply 处理回复内容
     */
    void handle(Long id, String reply);

    /**
     * 根据ID删除投诉
     *
     * @param id 投诉ID
     */
    void deleteById(Long id);
}
