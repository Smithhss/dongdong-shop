package com.cjc.service.impl;

import com.cjc.mapper.TbContentMapper;
import com.cjc.pojo.TbContent;
import com.cjc.service.ContentService;
import com.cjc.vo.TbContentVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ContentServiceImpl implements ContentService {

    @Autowired
    private TbContentMapper  contentMapper;

    @Override
    public Map<String, List<TbContentVo>> queryContentMap() {
        // 查询轮播图 1: 轮播图， 3：三条数据
        List<TbContent> list1 = contentMapper.queryList(1L,3);
        List<TbContentVo> vo1 = list1.stream().map(tbContent -> {
            TbContentVo tbContentVo = new TbContentVo();
            BeanUtils.copyProperties(tbContent, tbContentVo);
            return tbContentVo;
        }).toList();

        // 查询猜你喜欢   2： 猜你喜欢  4：查询四条
        List<TbContent> list2 = contentMapper.queryList(2L,4);
        List<TbContentVo> vo2 = list2.stream().map(tbContent -> {
            TbContentVo tbContentVo = new TbContentVo();
            BeanUtils.copyProperties(tbContent, tbContentVo);
            return tbContentVo;
        }).toList();

        HashMap<String, List<TbContentVo>> map = new HashMap<>();
        map.put("list1",vo1);
        map.put("list2",vo2);

        return map;
    }
}
