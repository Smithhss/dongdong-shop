package com.cjc.mapper;

import com.cjc.pojo.Brand;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BrandMapper {

    /*
     * 添加品牌
     */
    void addBrand(Brand brand);

    /*
     * 查询所有品牌
     */
    List<Brand> queryAllBrand();

    /*
     * 条件查询品牌
     */
    List<Brand> queryAllBrandByParams(Brand brand);

    /*
     * 根据id查询品牌
     */
    Brand queryBrandById(Long id);

    /*
     * 修改品牌
     */
    void updateBrand(Brand brand);

    /*
     * 删除品牌
     */
    void deleteBrand(Long id);

    /*
     * 批量删除品牌
     */
    void deleteBrandByIds(@Param("ids") List<Long> ids);
}
