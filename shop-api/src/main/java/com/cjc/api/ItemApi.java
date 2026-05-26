package com.cjc.api;

import com.cjc.pojo.TbItem;
import com.cjc.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("shop-goods-service")
public interface ItemApi {

    @GetMapping("/item/queryByItemId/{itemId}")
    Result<TbItem> queryByItemId(@PathVariable("itemId") Long itemId);
}
