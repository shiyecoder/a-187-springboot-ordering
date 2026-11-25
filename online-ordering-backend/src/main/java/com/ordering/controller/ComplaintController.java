package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Complaint;
import com.ordering.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 投诉管理控制器
 * 提供投诉的提交、查询、处理和删除功能
 * 用户可以对商家或订单进行投诉，管理员负责处理投诉并进行回复
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 分页查询投诉列表
     * 普通用户（userType=3）只能查看自己提交的投诉
     * 管理员可以查看所有投诉，并按条件筛选
     *
     * @param pageNum    当前页码，默认为第1页
     * @param pageSize   每页条数，默认每页10条
     * @param userId     投诉用户ID（可选）
     * @param merchantId 被投诉商家ID（可选）
     * @param type       投诉类型：1-食品质量，2-配送问题，3-服务态度，4-其他（可选）
     * @param status     处理状态：0-待处理，1-处理中，2-已处理，3-已驳回（可选）
     * @param request    HTTP请求对象
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Complaint>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {

        Long currentUserId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");

        /* 普通用户(userType=1)只能查看自己的投诉 */
        if (userType != null && userType == 1) {
            userId = currentUserId;
        }

        PageResult<Complaint> pageResult = complaintService.findList(pageNum, pageSize, userId, merchantId, type, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询投诉详情
     *
     * @param id 投诉ID
     * @return 投诉详细信息
     */
    @GetMapping("/{id}")
    public Result<Complaint> getById(@PathVariable Long id) {
        Complaint complaint = complaintService.findById(id);
        return Result.success(complaint);
    }

    /**
     * 提交投诉
     * 用户对商家或订单进行投诉，需选择投诉类型并描述投诉内容
     *
     * @param complaint 投诉信息，包含merchantId、orderId（可选）、type、content、images（可选）
     * @param request   HTTP请求对象
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Complaint complaint, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        complaint.setUserId(userId);
        complaintService.save(complaint);
        return Result.success();
    }

    /**
     * 处理投诉
     * 管理员对投诉进行回复处理，处理后投诉状态变更为已处理
     *
     * @param id     投诉ID
     * @param params 包含reply（处理回复内容）
     * @return 操作结果
     */
    @PutMapping("/{id}/handle")
    public Result<?> handle(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reply = params.get("reply");
        complaintService.handle(id, reply);
        return Result.success();
    }

    /**
     * 删除投诉
     *
     * @param id 投诉ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        complaintService.deleteById(id);
        return Result.success();
    }
}
