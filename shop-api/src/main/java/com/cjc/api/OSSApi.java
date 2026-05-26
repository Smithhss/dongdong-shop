package com.cjc.api;

import com.cjc.result.Result;
import jakarta.websocket.ClientEndpoint;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient("shop-oss-service")
public interface OSSApi {

    @PostMapping("/oss/deleteFile")
    Result deleteFile(@RequestBody Map<String,String> map);
}
