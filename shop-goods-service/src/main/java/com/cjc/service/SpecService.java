package com.cjc.service;

import com.cjc.dto.SpecAndOptionDto;
import com.cjc.pojo.TbSpecification;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.vo.TbSpecificationVo;

import java.util.List;

public interface SpecService {

    /**
     * 分页条件查询
     */
    PageList<TbSpecificationVo> queryPage(PageQueryParamsDto<TbSpecification> params);

    /**
     * 删除
     */
    void delete(Long specId);

    /**
     * 添加
     */
    void add(SpecAndOptionDto specAndOptionDto);

    /**
     * 根据specId查询两张表
     */
    TbSpecificationVo queryBySpecId(Long specId);

    /**
     * 修改
     */
    void update(SpecAndOptionDto specAndOptionDto);

    /**
     * 查询所有
     * @return
     */
    List<TbSpecificationVo> queryAllSpec();
}
