package com.cjc.service;

import com.cjc.vo.CartVo;

import java.util.List;
import java.util.Map;


public interface CartService {
    void addCart(Map<String, Object> map, String userId);

    List<CartVo> queryCartList(String userId);
}
