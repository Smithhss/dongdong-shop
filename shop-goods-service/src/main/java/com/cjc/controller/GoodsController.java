package com.cjc.controller;


import com.cjc.dto.InsertGoodsDto;
import com.cjc.pojo.TbGoods;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.result.Result;
import com.cjc.service.GoodsService;
import com.cjc.util.JwtUtil;
import com.cjc.vo.TbGoodsVo;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/goods")
public class GoodsController {


    @Autowired
    private GoodsService goodsService;

    /**
     * 添加商品操作
     * @return
     */
    @PostMapping("/insert")
    public Result insert(@RequestBody InsertGoodsDto insertGoodsDto, @RequestHeader String token){
        Claims claims = JwtUtil.parseJwt(token);
        String sellerId = claims.getId();
        insertGoodsDto.setSellerId(sellerId);
        goodsService.insert(insertGoodsDto);
        return Result.success();
    }

    /**
     * 分页查询
     */
    @PostMapping("/queryPage")
    public Result<PageList<TbGoodsVo>> queryPage(@RequestBody PageQueryParamsDto<TbGoods>  params){
        PageList<TbGoodsVo> ov = goodsService.queryPage(params);
        return Result.success(ov);
    }

    /**
     * 删除操作
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable("id") Long id){
        goodsService.delete(id);
        return Result.success();
    }

    /**
     * 根据商品id，查询商品详情信息
     */
    @GetMapping("/queryById/{id}")
    public Result<TbGoodsVo> queryById(@PathVariable("id") Long id){
        TbGoodsVo tbGoodsVo = goodsService.queryById(id);
        return Result.success(tbGoodsVo);
    }
}
