package com.cjc.service.impl;

import com.cjc.dto.TbTypeTemplateDto;
import com.cjc.mapper.TbItemCatMapper;
import com.cjc.mapper.TbTypeTemplateMapper;
import com.cjc.pojo.TbItemCat;
import com.cjc.pojo.TbTypeTemplate;
import com.cjc.pojo.TbTypeTemplateExample;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.service.TypeTemplateService;
import com.cjc.vo.TbTypeTemplateVo;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TypeTemplateServiceImpl implements TypeTemplateService {

    @Autowired
    private TbTypeTemplateMapper tbTypeTemplateMapper;

    @Autowired
    private TbItemCatMapper tbItemCatMapper;

    @Override
    public PageList<TbTypeTemplateVo> queryPage(PageQueryParamsDto<TbTypeTemplate> params) {

        Page<TbTypeTemplate> page = PageHelper.startPage(params.getPageNum(), params.getPageSize());

        TbTypeTemplateExample tbTypeTemplateExample = new TbTypeTemplateExample();
        if(params.getParams().getName()!=null && !"".equals(params.getParams().getName())){
            tbTypeTemplateExample.createCriteria().andNameLike("%" + params.getParams().getName() + "%");
        }

        List<TbTypeTemplate> tbTypeTemplates = tbTypeTemplateMapper.selectByExample(tbTypeTemplateExample);

        List<TbTypeTemplateVo> list = tbTypeTemplates.stream().map(tbTypeTemplate -> {
            TbTypeTemplateVo tbTypeTemplateVo = new TbTypeTemplateVo();
            BeanUtils.copyProperties(tbTypeTemplate, tbTypeTemplateVo);

            return tbTypeTemplateVo;
        }).toList();

        return new PageList<>(page.getTotal(), list);
    }

    @Override
    public void delete(Long id) {
        tbTypeTemplateMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void add(TbTypeTemplateDto tbTypeTemplateDto) {

        TbTypeTemplate tbTypeTemplate = new TbTypeTemplate();
        BeanUtils.copyProperties(tbTypeTemplateDto, tbTypeTemplate);

        tbTypeTemplateMapper.insertSelective(tbTypeTemplate);
    }

    @Override
    public void update(TbTypeTemplateDto tbTypeTemplateDto) {
        TbTypeTemplate tbTypeTemplate = new TbTypeTemplate();
        BeanUtils.copyProperties(tbTypeTemplateDto, tbTypeTemplate);

        tbTypeTemplateMapper.updateByPrimaryKeySelective(tbTypeTemplate);
    }

    @Override
    public TbTypeTemplateVo typeTemplateService(Long id) {
        // 根据id，查询itemCat表
        TbItemCat tbItemCat = tbItemCatMapper.selectByPrimaryKey(id);
        Long typeId = tbItemCat.getTypeId();

        // tb_type_template
        TbTypeTemplate tbTypeTemplate = tbTypeTemplateMapper.selectByPrimaryKey(typeId);

        TbTypeTemplateVo tbTypeTemplateVo = new TbTypeTemplateVo();
        BeanUtils.copyProperties(tbTypeTemplate, tbTypeTemplateVo);

        return tbTypeTemplateVo;
    }
}
