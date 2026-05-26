package com.cjc.query;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *      *  分页 和 条件查询 参数：
 *      *     当前页： pageNum
 *      *     每页条数： pageSize
 *      *     条件查询：  brand
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageQueryParamsDto<T> {

    private Integer pageNum = 0;
    private Integer pageSize = 5;
    private T params;

}
