package com.cjc.controller;

import com.cjc.pojo.TbItem;
import com.cjc.result.Result;
import com.cjc.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/item")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping("/queryByItemId/{itemId}")
    public Result<TbItem> queryByItemId(@PathVariable("itemId") Long itemId){
        TbItem item = itemService.queryByItemId(itemId);
        return Result.success(item);
    }
}
