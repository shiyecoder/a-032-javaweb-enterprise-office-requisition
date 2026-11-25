package com.office.util;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装类
 * 用于统一返回分页查询的数据
 */
public class PageResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;
    /** 当前页数据列表 */
    private List<?> rows;
    /** 当前页码 */
    private int pageNum;
    /** 每页数量 */
    private int pageSize;

    public PageResult() {}

    public PageResult(long total, List<?> rows) {
        this.total = total;
        this.rows = rows;
    }

    public PageResult(long total, List<?> rows, int pageNum, int pageSize) {
        this.total = total;
        this.rows = rows;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public List<?> getRows() { return rows; }
    public void setRows(List<?> rows) { this.rows = rows; }
    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
}
