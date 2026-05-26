package com.cjc.service.impl;

import com.cjc.api.OSSApi;
import com.cjc.dto.InsertGoodsDto;
import com.cjc.mapper.TbGoodsDescMapper;
import com.cjc.mapper.TbGoodsMapper;
import com.cjc.pojo.TbGoods;
import com.cjc.pojo.TbGoodsDesc;
import com.cjc.pojo.TbGoodsExample;
import com.cjc.pojo.TbItemCat;
import com.cjc.query.PageList;
import com.cjc.query.PageQueryParamsDto;
import com.cjc.service.GoodsService;
import com.cjc.service.ItemCatService;
import com.cjc.vo.TbGoodsDescVo;
import com.cjc.vo.TbGoodsVo;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;


@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private ItemCatService itemCatService;

    @Autowired
    private TbGoodsMapper tbGoodsMapper;

    @Autowired
    private TbGoodsDescMapper tbGoodsDescMapper;

    @Autowired
    private OSSApi ossApi;

    @Transactional // 事务
    @Override
    public void insert(InsertGoodsDto insertGoodsDto) {
        // 先加tb_goods表
        TbGoods tbGoods = new TbGoods();
        BeanUtils.copyProperties(insertGoodsDto, tbGoods);
        tbGoods.setAuditStatus(TbGoods.STATUS_NOT_AUDIT);
        tbGoods.setIsMarketable(TbGoods.MARKETABLE_DOWN);

        List<Long> category = insertGoodsDto.getCategory();
        // 根据最后一级分类，查询模版id
        Long id = category.get(category.size() - 1);
        TbItemCat tbItemCat = itemCatService.queryById(id);
        tbGoods.setTypeTemplateId(tbItemCat.getTypeId());

        if(category.size()==1){
            tbGoods.setCategory1Id(category.get(0));
        }
        if(category.size()==2){
            tbGoods.setCategory1Id(category.get(0));
            tbGoods.setCategory2Id(category.get(1));
        }
        if(category.size()==3){
            tbGoods.setCategory1Id(category.get(0));
            tbGoods.setCategory2Id(category.get(1));
            tbGoods.setCategory3Id(category.get(2));
        }

        // 获取自增的主键
        tbGoodsMapper.insertSelective(tbGoods);

        // 再加tb_goods_desc表
        TbGoodsDesc tbGoodsDesc = new TbGoodsDesc();
        BeanUtils.copyProperties(insertGoodsDto.getGoodsDescDto(), tbGoodsDesc);
        tbGoodsDesc.setGoodsId(tbGoods.getId());
        tbGoodsDescMapper.insertSelective(tbGoodsDesc);
    }

    @Override
    public PageList<TbGoodsVo> queryPage(PageQueryParamsDto<TbGoods> params) {
        Page<TbGoods> page = PageHelper.startPage(params.getPageNum(), params.getPageSize());

        TbGoodsExample tbGoodsExample = new TbGoodsExample();
        if(params.getParams().getAuditStatus()!=null && !"".equals(params.getParams().getAuditStatus())){
            tbGoodsExample.createCriteria().andAuditStatusEqualTo(params.getParams().getAuditStatus());
        }
        if(params.getParams().getGoodsName()!=null && !"".equals(params.getParams().getGoodsName())){
            tbGoodsExample.createCriteria().andGoodsNameLike("%" + params.getParams().getGoodsName() + "%");
        }
        List<TbGoods> tbGoods = tbGoodsMapper.selectByExample(tbGoodsExample);

        List<TbGoodsVo> tbGoodsVos = tbGoods.stream().map(tbGood -> {
            TbGoodsVo tbGoodsVo = new TbGoodsVo();
            BeanUtils.copyProperties(tbGood, tbGoodsVo);
            return tbGoodsVo;
        }).toList();

        PageList<TbGoodsVo> pagelist = new PageList<>(page.getTotal(), tbGoodsVos);

        return pagelist;
    }

    @Override
    public void delete(Long id) {
        // 删除本地数据
        TbGoods tbGoods = tbGoodsMapper.selectByPrimaryKey(id);
        String url = tbGoods.getSmallPic();
        tbGoodsMapper.deleteByPrimaryKey(id);

        // 删除oss中的图片
        HashMap<String, String> map = new HashMap<>();
        map.put("url",url);
        ossApi.deleteFile(map);
    }

    @Override
    public TbGoodsVo queryById(Long id) {
        // 两张表， goods,  goods_desc
        TbGoods tbGoods = tbGoodsMapper.selectByPrimaryKey(id);
        TbGoodsVo tbGoodsVo = new TbGoodsVo();
        BeanUtils.copyProperties(tbGoods, tbGoodsVo);
        TbGoodsDesc tbGoodsDesc = tbGoodsDescMapper.selectByPrimaryKey(id);
        TbGoodsDescVo tbGoodsDescVo = new TbGoodsDescVo();
        BeanUtils.copyProperties(tbGoodsDesc, tbGoodsDescVo);

        tbGoodsVo.setGoodsDesc(tbGoodsDescVo);

        return tbGoodsVo;
    }
}
