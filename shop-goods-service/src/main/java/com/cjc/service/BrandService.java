package com.cjc.service;

import com.cjc.pojo.Brand;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.vo.BrandVo;

import java.util.List;

public interface BrandService {

    /**
     * 添加品牌
     * @param brand
     */
    void addBrand(Brand brand);

    /**
     * 查询所有品牌
     * @return
     */
    List<BrandVo> queryAllBrand();

    /**
     * 根据id查询品牌
     * @param id
     * @return
     */
    Brand queryBrandById(Long id);

    /**
     * 修改品牌
     * @param brand
     */
    void updateBrand(Brand brand);

    /**
     * 删除品牌
     * @param id
     */
    void deleteBrand(Long id);

    /**
     * 批量删除品牌
     * @param ids
     */
    void deleteBrandByIds(List<Long> ids);

    /**
     *  前端需要的数据：  PageList
     *    总条数： totals
     *    每页数据： list<Brand>
     *
     *  分页 和 条件查询 参数：
     *     当前页： pageNum
     *     每页条数： pageSize
     *     条件查询：  brand
     */
    PageList<BrandVo> queryBrandByPage(PageQueryParamsDto<Brand>  params);
}
