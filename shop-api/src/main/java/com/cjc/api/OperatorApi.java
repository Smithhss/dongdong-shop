package com.cjc.api;

import com.cjc.pojo.TbOperator;
import com.cjc.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("shop-operator-service")  // 服务名
public interface OperatorApi {

    @GetMapping("/operator/queryByUsername")
    Result<TbOperator> queryByUsername(@RequestParam("username") String username);
}
