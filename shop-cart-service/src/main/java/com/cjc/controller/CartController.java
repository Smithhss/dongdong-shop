package com.cjc.controller;


import com.cjc.result.Result;
import com.cjc.service.CartService;
import com.cjc.util.JwtUtil;
import com.cjc.vo.CartVo;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController {


    @Autowired
    private CartService cartService;

    /**
     * 添加购物车
     *   参数： 商品id， 数量
     */
    @PostMapping("/addCart")
    public Result addCart(@RequestHeader String token, @RequestBody Map<String,Object> map){

        Claims claims = JwtUtil.parseJwt(token);
        String userId = claims.getId();

        cartService.addCart(map,userId);

        return Result.success();
    }

    /**
     * 查询购物车列表页
     */
    @GetMapping("/queryCartList")
    public Result<List<CartVo>> queryCartList(@RequestHeader String token){

        Claims claims = JwtUtil.parseJwt(token);
        String userId = claims.getId();

        List<CartVo> cartVos = cartService.queryCartList(userId);

        return Result.success(cartVos);
    }
}
