package com.cjc.service;

import com.cjc.dto.InsertGoodsDto;
import com.cjc.pojo.TbGoods;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.vo.TbGoodsVo;

public interface GoodsService {

    void insert(InsertGoodsDto insertGoodsDto);

    PageList<TbGoodsVo> queryPage(PageQueryParamsDto<TbGoods> params);

    void delete(Long id);

    TbGoodsVo queryById(Long id);
}
