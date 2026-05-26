package com.cjc.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 一个店铺：  理解为一个购物车
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartVo implements java.io.Serializable {

    private String seller; // 店铺名字


    // 商品集合
    private List<DetailVo> detailVos = new ArrayList<>();
}
