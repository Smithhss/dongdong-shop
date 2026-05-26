package com.cjc.service.impl;

import com.cjc.mapper.TbItemMapper;
import com.cjc.pojo.TbItem;
import com.cjc.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private TbItemMapper tbItemMapper;

    @Override
    public TbItem queryByItemId(Long itemId) {
        return tbItemMapper.selectByPrimaryKey(itemId);
    }
}
