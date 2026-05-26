package com.cjc.service;

import com.cjc.dto.TbTypeTemplateDto;
import com.cjc.pojo.TbTypeTemplate;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.vo.TbTypeTemplateVo;

public interface TypeTemplateService {

    /**
     * 分页条件查询
     * @param params
     * @return
     */
    PageList<TbTypeTemplateVo> queryPage(PageQueryParamsDto<TbTypeTemplate>  params);

    /**
     * 删除操作
     */
    void delete(Long id);

    /**
     * 添加操作
     */
    void add(TbTypeTemplateDto tbTypeTemplateDto);

    /**
     * 修改操作
     */
    void update(TbTypeTemplateDto tbTypeTemplateDto);

    /**
     * 跟itemCatId 查询模板信息
     * @param id
     * @return
     */
    TbTypeTemplateVo typeTemplateService(Long id);
}
