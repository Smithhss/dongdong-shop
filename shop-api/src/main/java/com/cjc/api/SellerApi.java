package com.cjc.api;

import com.cjc.pojo.TbSeller;
import com.cjc.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient("shop-seller-service")
public interface SellerApi {


    @GetMapping("/seller/queryBySellerId")
    Result<TbSeller> queryBySellerId(@RequestParam("sellerId") String sellerId);
}
