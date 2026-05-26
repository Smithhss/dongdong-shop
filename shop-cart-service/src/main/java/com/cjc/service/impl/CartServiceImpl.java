package com.cjc.service.impl;

import com.cjc.api.ItemApi;
import com.cjc.pojo.TbItem;
import com.cjc.result.Result;
import com.cjc.service.CartService;
import com.cjc.vo.CartVo;
import com.cjc.vo.DetailVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private ItemApi itemApi;

    @Override
    public void addCart(Map<String, Object> map, String userId) {

        /**
         * hash:
         *  cartList:
         *      userId: List<CartVo>
         */
        Long itemId = Long.valueOf(map.get("itemId").toString());
        Integer num = Integer.valueOf(map.get("num").toString());

        // 1. 根据用户id获取该用户的购物车列表，判断该购物车列表是否为空
        List<CartVo> cartVos = (List<CartVo>)redisTemplate.boundHashOps("cartList").get(userId);
        if(cartVos==null){
            cartVos = new ArrayList<>();
        }

        // 根据itemId查询item对象。
        Result<TbItem> tbItemResult = itemApi.queryByItemId(itemId);
        TbItem tbItem = tbItemResult.getData();

        // 2. 判断商家是否在购物车列表中
        CartVo cartVo = null;
        for (CartVo cartVo1 : cartVos) {
            if(Objects.equals(cartVo1.getSeller(),tbItem.getSeller())){
                cartVo = cartVo1;
                break;
            }
        }
        // 3. 商家不在购物车列表中
        if(cartVo==null){
            if(num>0){
                // 创建商家对象，创建商品对象，把商家对象放入购物车列表中，把商品对象放入商家中。
                CartVo cartVo2 = new CartVo();
                cartVo2.setSeller(tbItem.getSeller());
                List<DetailVo> detailVos = new ArrayList<>();
                // 创建DetailVo对象
                DetailVo detailVo = new DetailVo();
                detailVo.setItemId(itemId);
                detailVo.setGoodsId(tbItem.getGoodsId());
                detailVo.setTitle(tbItem.getTitle());
                detailVo.setPrice(tbItem.getPrice());
                detailVo.setNum(num);
                detailVo.setTotalFee(tbItem.getPrice().multiply(new BigDecimal(num)));
                detailVo.setPicPath(tbItem.getImage());
                detailVo.setSellerId(tbItem.getSeller());
                detailVos.add(detailVo);
                cartVo2.setDetailVos(detailVos);
                cartVos.add(cartVo2);
            }

        }else{
            // 4. 商家在购物车列表中
            // 判断该商品是否在商家中已存在
            DetailVo detailVo = null;
            List<DetailVo> detailVos = cartVo.getDetailVos();
            for (DetailVo detailVo1 : detailVos) {
                if(Objects.equals(detailVo1.getItemId(),itemId)){
                    detailVo = detailVo1;
                }
            }
            // 商品不存在
            if(detailVo==null){
                if(num>0){
                    // 创建商品对象，添加到商家中。
                    DetailVo detailVo1 = new DetailVo();
                    detailVo1.setItemId(itemId);
                    detailVo1.setGoodsId(tbItem.getGoodsId());
                    detailVo1.setTitle(tbItem.getTitle());
                    detailVo1.setPrice(tbItem.getPrice());
                    detailVo1.setNum(num);
                    detailVo1.setTotalFee(tbItem.getPrice().multiply(new BigDecimal(num)));
                    detailVo1.setPicPath(tbItem.getImage());
                    detailVo1.setSellerId(tbItem.getSeller());
                    detailVos.add(detailVo1);
                }
            }else {
                // 商品存在，
                // 修改商品数量, 修改商品总价
                detailVo.setNum(detailVo.getNum()+num);
                detailVo.setTotalFee(tbItem.getPrice().multiply(new BigDecimal(detailVo.getNum())));
            }

            // 如果商品数量小于等于0,则把该商品移除
            if(detailVo.getNum()<=0){
                detailVos.remove(detailVo);
            }

            // 判断detailVos长度是否为0，则删除该商家
            if(detailVos.size()==0){
                cartVos.remove(cartVo);
            }
        }

        // 购物车列表对象存入redis中。
        redisTemplate.boundHashOps("cartList").put(userId,cartVos);

        // 判断商家列表长度是否为0，则删除该用户
        if(cartVos.size()==0){
            redisTemplate.boundHashOps("cartList").delete(userId);
        }

    }

    @Override
    public List<CartVo> queryCartList(String userId) {
        return (List<CartVo>) redisTemplate.boundHashOps("cartList").get(userId);
    }
}
