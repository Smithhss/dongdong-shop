package com.cjc.controller;


import com.cjc.dto.TbTypeTemplateDto;
import com.cjc.pojo.TbTypeTemplate;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.result.Result;
import com.cjc.service.TypeTemplateService;
import com.cjc.vo.TbTypeTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/typeTemplate")
public class TyTypeTemplateController {

    @Autowired
    private TypeTemplateService typeTemplateService;

    /**
     * 分页
     */
    @PostMapping("/queryPage")
    public Result<PageList<TbTypeTemplateVo>> queryPage(@RequestBody PageQueryParamsDto<TbTypeTemplate>  params){
        PageList pageList = typeTemplateService.queryPage(params);
        return Result.success(pageList);
    }

    /**
     * 删除操作
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable("id") Long id){
        typeTemplateService.delete(id);
        return Result.success();
    }

    /**
     * 保存操作
     */
    @PostMapping("/save")
    public Result save(@RequestBody TbTypeTemplateDto tbTypeTemplateDto){
        if(tbTypeTemplateDto.getId()==null){
            // 添加操作
            typeTemplateService.add(tbTypeTemplateDto);
        }else{
            typeTemplateService.update(tbTypeTemplateDto);
        }
        return Result.success();
    }

    @GetMapping("/queryBrandIdsByItemcatId/{id}")
    public Result queryBrandIdsByItemcatId(@PathVariable("id") Long id){
        TbTypeTemplateVo tb = typeTemplateService.typeTemplateService(id);
        return Result.success(tb);
    }
}
