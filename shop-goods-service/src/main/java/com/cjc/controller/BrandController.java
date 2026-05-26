package com.cjc.controller;


import com.cjc.pojo.Brand;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.result.Result;
import com.cjc.service.BrandService;
import com.cjc.vo.BrandVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "品牌管理")
@RestController
@RequestMapping("/brand")
public class BrandController {

    @Autowired
    private BrandService brandService;

    /**
     * 分页查询
     */
    @Operation(summary = "分页查询", description = "分页查询品牌信息")
    @PostMapping("/queryPage")
    public Result<PageList<BrandVo>> queryPage(@RequestBody PageQueryParamsDto<Brand> params){
        PageList<BrandVo> pageList = brandService.queryBrandByPage(params);
        return Result.success(pageList);
    }

    /**
     * 参数应该用dto接收。
     * @param brand
     * @return
     */
    @Operation(summary = "品牌添加操作")
    @PostMapping("/add")
    public Result add(@RequestBody Brand brand){
        brandService.addBrand(brand);
        return Result.success();
    }

    /**
     * 修改
     * @param brand
     * @return
     */
    @PostMapping("/update")
    public Result update(@RequestBody Brand brand){
        brandService.updateBrand(brand);
        return Result.success();
    }

    /**
     * 删除操作
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable("id") Long id){
        brandService.deleteBrand(id);
        return Result.success();
    }

    /**
     * 批量删除
     * @param ids
     * @return
     */
    @PatchMapping("/batchDelete")
    public Result batchDelete(@RequestBody List<Long> ids){
        brandService.deleteBrandByIds(ids);
        return Result.success();
    }

    /**
     * 保存操作
     */
    @PostMapping("/save")
    public Result save(@RequestBody Brand brand){
        if(brand.getId()!=null){  // 修改操作
            brandService.updateBrand(brand);
        }else{ // 添加操作
            brandService.addBrand(brand);
        }
        return Result.success();
    }

    /**
     * 查询所有品牌信息
     */
    @GetMapping("/queryAllBrand")
    public Result<List<BrandVo>> queryAllBrand(){

        //throw new BusinessException(AppConstantsEnum.PARAM_ERROR.getCode(),AppConstantsEnum.PARAM_ERROR.getMessage());
//        if(true){
//            // throw new BusinessException(AppConstantsEnum.PARAM_ERROR);
//            int i = 1/0;
//        }
        List<BrandVo> brands = brandService.queryAllBrand();
        return Result.success(brands);
    }
}
