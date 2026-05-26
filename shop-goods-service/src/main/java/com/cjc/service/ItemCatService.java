package com.cjc.service;


import com.cjc.pojo.TbItemCat;
import com.cjc.vo.TbItemCatVo;
import com.cjc.vo.TbTypeTemplateVo;

import java.util.List;
import java.util.Map;

public interface ItemCatService {

    List<Map<String, Object>> queryAll();

    void update(TbItemCatVo itemCatVo);

    TbTypeTemplateVo queryTemplateById(Long id);

    TbItemCat queryById(Long id);
}
