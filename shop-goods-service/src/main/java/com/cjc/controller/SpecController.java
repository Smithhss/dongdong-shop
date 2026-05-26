package com.cjc.controller;


import com.cjc.aop.AnnoLog;
import com.cjc.dto.SpecAndOptionDto;
import com.cjc.pojo.TbSpecification;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.result.Result;
import com.cjc.service.SpecService;
import com.cjc.vo.TbSpecificationVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/spec")
public class SpecController {

    @Autowired
    private SpecService specService;

    /**
     * 查询分页
     * @param params
     * @return
     */
    @PostMapping("/queryPage")
    public Result<PageList<TbSpecificationVo>> queryPage(@RequestBody PageQueryParamsDto<TbSpecification> params){
        PageList<TbSpecificationVo> pagelist = specService.queryPage(params);
        return Result.success(pagelist);
    }

    /**
     * 删除操作
     */
    @DeleteMapping("/deleteById/{specId}")
    public Result delete(@PathVariable("specId") Long specId){
        specService.delete(specId);
        return Result.success();
    }

    /**
     * 根据specId查询
     */
    @GetMapping("/queryBySpecId/{specId}")
    public Result<TbSpecificationVo> queryBySpecId(@PathVariable("specId") Long specId){
        TbSpecificationVo tbSpecificationVo = specService.queryBySpecId(specId);
        return Result.success(tbSpecificationVo);
    }


    /**
     * 添加和修改操作
     * @return
     */
    @PostMapping("/save")
    public Result save(@RequestBody SpecAndOptionDto specAndOptionDto){
        if(specAndOptionDto.getId()==null){
            // 添加操作
            specService.add(specAndOptionDto);
        }else{
            specService.update(specAndOptionDto);
        }
        return Result.success();
    }

    /**
     * 查询所有规格
     */
    @AnnoLog
    @GetMapping("/queryAllSpec")
    public Result<List<TbSpecificationVo>> queryAllSpec(){
        List<TbSpecificationVo> vos = specService.queryAllSpec();

        return Result.success(vos);
    }

}
