package com.cjc.service.impl;

import com.cjc.mapper.BrandMapper;
import com.cjc.pojo.Brand;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.service.BrandService;
import com.cjc.vo.BrandVo;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandServiceImpl implements BrandService {

    @Autowired
    private BrandMapper brandMapper;

    @Override
    public void addBrand(Brand brand) {
        brandMapper.addBrand( brand);
    }

    @Override
    public List<BrandVo> queryAllBrand() {
        List<Brand> brands = brandMapper.queryAllBrand();

        List<BrandVo> list = brands.stream().map(brand -> {
            BrandVo brandVo = new BrandVo();
            BeanUtils.copyProperties(brand, brandVo);
            return brandVo;
        }).toList();

        return list;
    }

    @Override
    public Brand queryBrandById(Long id) {
        return brandMapper.queryBrandById(id);
    }

    @Override
    public void updateBrand(Brand brand) {
        brandMapper.updateBrand(brand);
    }

    @Override
    public void deleteBrand(Long id) {
        brandMapper.deleteBrand( id);
    }

    @Override
    public void deleteBrandByIds(List<Long> ids) {
        brandMapper.deleteBrandByIds(ids);
    }

    @Override
    public PageList<BrandVo> queryBrandByPage(PageQueryParamsDto<Brand> params) {

        Page<Brand> page = PageHelper.startPage(params.getPageNum(), params.getPageSize());

        List<Brand> brands = brandMapper.queryAllBrandByParams(params.getParams());
        // stream
        List<BrandVo> rows = brands.stream().map(brand -> {
            BrandVo brandVo = new BrandVo();

            BeanUtils.copyProperties(brand, brandVo);

            return brandVo;
        }).toList();
        // 分页数据
        PageList<BrandVo> pageList = new PageList<>(page.getTotal(), rows);

        return pageList;
    }
}
