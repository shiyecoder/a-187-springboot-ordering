package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Merchant;

import java.util.List;
import java.util.Map;

/**
 * 商家服务接口
 * 提供商家管理的业务逻辑操作，包括商家信息的增删改查、审核以及统计分析功能
 */
public interface MerchantService {

    /**
     * 根据ID查询商家信息
     *
     * @param id 商家ID
     * @return 商家信息，不存在则返回null
     */
    Merchant findById(Long id);

    /**
     * 根据关联用户ID查询商家信息
     *
     * @param userId 关联的系统用户ID
     * @return 商家信息，不存在则返回null
     */
    Merchant findByUserId(Long userId);

    /**
     * 分页条件查询商家列表
     *
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param storeName 店铺名称（模糊查询，可为null）
     * @param status    店铺状态（可为null）
     * @param userId    关联用户ID（可为null）
     * @return 分页查询结果
     */
    PageResult<Merchant> findList(Integer pageNum, Integer pageSize, String storeName, Integer status, Long userId);

    /**
     * 新增商家
     *
     * @param merchant 商家信息
     */
    void save(Merchant merchant);

    /**
     * 更新商家信息
     *
     * @param merchant 商家信息（需包含商家ID）
     */
    void update(Merchant merchant);

    /**
     * 根据ID删除商家
     *
     * @param id 商家ID
     */
    void deleteById(Long id);

    /**
     * 审核商家入驻申请
     * 管理员对商家进行审核，通过或驳回
     *
     * @param id     商家ID
     * @param status 审核结果状态：1-通过（营业中），3-驳回（已关闭）
     */
    void audit(Long id, Integer status);

    /**
     * 统计商家总数
     *
     * @return 商家总数
     */
    int countTotal();

    /**
     * 查询销量排行前N名的商家
     *
     * @param limit 返回数量
     * @return 商家名称和月销量的列表
     */
    List<Map<String, Object>> findTopSales(int limit);
}
