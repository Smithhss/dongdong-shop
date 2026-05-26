package com.cjc.controller;

import com.cjc.result.Result;
import com.cjc.service.ItemCatService;
import com.cjc.vo.TbItemCatVo;
import com.cjc.vo.TbTypeTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/item")
public class ItemCatController {

    @Autowired
    private ItemCatService itemCatService;

    @GetMapping("/queryAll")
    public Result<List<Map<String, Object>>> queryAll() {
        List<Map<String, Object>> maps = itemCatService.queryAll();
        return Result.success(maps);

    }

    /**
     *
     * 修改
     */
    @PostMapping("/update")
    public Result update(@RequestBody TbItemCatVo itemCatVo){
        itemCatService.update(itemCatVo);
        return Result.success();
    }

    /**
     * 根据id查询
     */
    @GetMapping("/queryTemplateById/{id}")
    public Result<TbTypeTemplateVo> queryTemplateById(@PathVariable("id") Long id){
        TbTypeTemplateVo typeTemplateVo = itemCatService.queryTemplateById(id);
        return Result.success(typeTemplateVo);
    }

}
