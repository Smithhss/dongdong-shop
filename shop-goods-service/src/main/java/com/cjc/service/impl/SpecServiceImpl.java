package com.cjc.service.impl;

import com.cjc.dto.SpecAndOptionDto;
import com.cjc.mapper.TbSpecificationMapper;
import com.cjc.mapper.TbSpecificationOptionMapper;
import com.cjc.pojo.TbSpecification;
import com.cjc.pojo.TbSpecificationExample;
import com.cjc.pojo.TbSpecificationOption;
import com.cjc.pojo.TbSpecificationOptionExample;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.service.SpecService;
import com.cjc.vo.TbSpecificationOptionVo;
import com.cjc.vo.TbSpecificationVo;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SpecServiceImpl implements SpecService {



    @Autowired
    private TbSpecificationMapper tbSpecificationMapper;

    @Autowired
    private TbSpecificationOptionMapper tbSpecificationOptionMapper;

    @Override
    public PageList<TbSpecificationVo> queryPage(PageQueryParamsDto<TbSpecification> params) {

        Page<TbSpecification> page = PageHelper.startPage(params.getPageNum(), params.getPageSize());

        TbSpecificationExample example = new TbSpecificationExample();

        if(params.getParams().getSpecName()!=null
                && !"".equals(params.getParams().getSpecName())){
            example.createCriteria().andSpecNameLike("%" + params.getParams().getSpecName() + "%");
        }

        List<TbSpecification> list = tbSpecificationMapper.selectByExample(example);
        // 把实体类转成vo
        List<TbSpecificationVo> rows = list.stream().map(tbSpecification -> {
            TbSpecificationVo tbSpecificationVo = new TbSpecificationVo();
            BeanUtils.copyProperties(tbSpecification, tbSpecificationVo);
            return tbSpecificationVo;
        }).toList();

        return new PageList<>(page.getTotal(), rows);
    }

    @Transactional
    @Override
    public void delete(Long specId) {

        TbSpecificationOptionExample tbSpecificationOptionExample = new TbSpecificationOptionExample();
        tbSpecificationOptionExample.createCriteria().andSpecIdEqualTo(specId);
        // 删除两张表
        tbSpecificationOptionMapper.deleteByExample(tbSpecificationOptionExample);

        tbSpecificationMapper.deleteByPrimaryKey(specId);

    }

    @Transactional
    @Override
    public void add(SpecAndOptionDto specAndOptionDto) {

        // 添加两张表 tb_spec
        TbSpecification tbSpecification = new TbSpecification();
        tbSpecification.setSpecName(specAndOptionDto.getSpecName());
        tbSpecificationMapper.add(tbSpecification); // 返回自增的主键

        // tb_spec_option
        List<TbSpecificationOption> options = specAndOptionDto.getOptions();
        options.forEach(option -> {
            option.setSpecId(tbSpecification.getId());
            tbSpecificationOptionMapper.insert( option);
        });
    }

    @Override
    public TbSpecificationVo queryBySpecId(Long specId) {
        // 查询两张表
        // tb_spec
        TbSpecification tbSpecification = tbSpecificationMapper.selectByPrimaryKey(specId);

        // tb_spec_option
        TbSpecificationOptionExample tbSpecificationOptionExample = new TbSpecificationOptionExample();
        tbSpecificationOptionExample.createCriteria().andSpecIdEqualTo(specId);
        List<TbSpecificationOption> tbSpecificationOptions = tbSpecificationOptionMapper.selectByExample(tbSpecificationOptionExample);


        List<TbSpecificationOptionVo> list = tbSpecificationOptions.stream().map(option -> {
            TbSpecificationOptionVo tbSpecificationOptionVo = new TbSpecificationOptionVo();
            BeanUtils.copyProperties(option, tbSpecificationOptionVo);
            return tbSpecificationOptionVo;
        }).toList();

        TbSpecificationVo tbSpecificationVo = new TbSpecificationVo();
        BeanUtils.copyProperties(tbSpecification, tbSpecificationVo);
        tbSpecificationVo.setOptions(list);

        return tbSpecificationVo;
    }

    @Override
    public void update(SpecAndOptionDto specAndOptionDto) {

        // 两张表  tb_spec
        TbSpecification tbSpecification = new TbSpecification();
        tbSpecification.setId(specAndOptionDto.getId());
        tbSpecification.setSpecName(specAndOptionDto.getSpecName());
        tbSpecificationMapper.updateByPrimaryKeySelective(tbSpecification);

        // tb_spec_option
        // 先根据specid删除
        TbSpecificationOptionExample tbSpecificationOptionExample = new TbSpecificationOptionExample();
        tbSpecificationOptionExample.createCriteria().andSpecIdEqualTo(specAndOptionDto.getId());
        tbSpecificationOptionMapper.deleteByExample(tbSpecificationOptionExample);
        
        // 重新添加
        List<TbSpecificationOption> options = specAndOptionDto.getOptions();
        options.forEach(option -> {
            if(option.getSpecId()==null){
                option.setSpecId(specAndOptionDto.getId());
            }
            tbSpecificationOptionMapper.insert(option);
        });

    }

    @Override
    public List<TbSpecificationVo> queryAllSpec() {

        List<TbSpecification> list = tbSpecificationMapper.selectByExample(null);

        List<TbSpecificationVo> voList = list.stream().map(tbSpecification -> {
            TbSpecificationVo tbSpecificationVo = new TbSpecificationVo();
            BeanUtils.copyProperties(tbSpecification, tbSpecificationVo);
            return tbSpecificationVo;
        }).toList();

        return voList;
    }
}
