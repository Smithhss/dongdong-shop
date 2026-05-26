package com.cjc.controller;


import com.cjc.dto.UpdateSellerPasswordDto;
import com.cjc.pojo.TbSeller;
import com.cjc.result.Result;
import com.cjc.service.SellerService;
import com.cjc.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/seller")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    /**
     * 根据商家id查询商家信息
     * @param sellerId
     * @return
     */
    @GetMapping("/queryBySellerId")
    public Result<TbSeller> queryBySellerId(@RequestParam("sellerId") String sellerId) {
        TbSeller tbSeller = sellerService.queryBySellerId(sellerId);
        return Result.success(tbSeller);
    }

    /**
     * 查询当前登录人信息
     * @param token
     * @return
     */
    @GetMapping("/getSellerInfo")
    public Result<TbSeller> querySellerInfo(@RequestHeader String token){

        // 解析token
        Claims claims = JwtUtil.parseJwt(token);
        String id = claims.getId();
        TbSeller tbSeller = sellerService.queryBySellerId(id);

        // 脱敏操作
        tbSeller.setPassword("");
        tbSeller.setSalt("");

        return Result.success(tbSeller);

    }

    /**
     * 修改操作
     * @return
     */
    @PostMapping("/updateSeller")
    public Result updateSeller(@RequestBody TbSeller tbSeller){
        sellerService.updateSeller(tbSeller);
        return Result.success();
    }


    @PostMapping("/updateSellerPassword")
    public Result updateSellerPassword(@RequestBody UpdateSellerPasswordDto dto,@RequestHeader String token){

        // 解析token
        Claims claims = JwtUtil.parseJwt(token);
        String id = claims.getId();

        sellerService.updateSellerPassword(dto,id);
        return Result.success();
    }

    /**
     * 简单注册功能
     */
    @PostMapping("/sellerRegister")
    public Result sellerRegister(@RequestBody Map<String,String> map){
        sellerService.sellerRegister(map);
        return Result.success();
    }

}
