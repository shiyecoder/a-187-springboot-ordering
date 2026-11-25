package com.ordering.common;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果封装类
 * 用于封装分页查询返回的数据，包含总记录数和当前页的数据列表
 *
 * @param <T> 数据列表中元素的泛型类型
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数：符合查询条件的数据总条数 */
    private long total;

    /** 当前页数据列表：当前分页返回的数据集合 */
    private List<T> list;

    /**
     * 无参构造方法
     */
    public PageResult() {
    }

    /**
     * 全参构造方法
     *
     * @param total 总记录数
     * @param list  当前页数据列表
     */
    public PageResult(long total, List<T> list) {
        this.total = total;
        this.list = list;
    }

    /**
     * 获取总记录数
     *
     * @return 总记录数
     */
    public long getTotal() {
        return total;
    }

    /**
     * 设置总记录数
     *
     * @param total 总记录数
     */
    public void setTotal(long total) {
        this.total = total;
    }

    /**
     * 获取当前页数据列表
     *
     * @return 当前页数据列表
     */
    public List<T> getList() {
        return list;
    }

    /**
     * 设置当前页数据列表
     *
     * @param list 当前页数据列表
     */
    public void setList(List<T> list) {
        this.list = list;
    }
}
