package com.cjc.service.impl;

import com.cjc.dto.UpdateSellerPasswordDto;
import com.cjc.enums.AppConstantsEnum;
import com.cjc.exception.BusinessException;
import com.cjc.mapper.TbSellerMapper;
import com.cjc.pojo.TbSeller;
import com.cjc.pojo.TbSellerExample;
import com.cjc.service.SellerService;
import com.cjc.util.ShiroUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.cjc.enums.AppConstantsEnum.*;

@Service
public class SellerServiceImpl implements SellerService {

    @Autowired
    private TbSellerMapper tbSellerMapper;

    @Override
    public TbSeller queryBySellerId(String sellerId) {

        TbSellerExample tbSellerExample = new TbSellerExample();
        tbSellerExample.createCriteria().andSellerIdEqualTo(sellerId);

        List<TbSeller> sellers = tbSellerMapper.selectByExample(tbSellerExample);
        if (sellers != null && sellers.size() > 0) {
            return sellers.get(0);
        }
        return null;
    }

    @Override
    public void updateSeller(TbSeller tbSeller) {

        // 校验
        tbSellerMapper.updateByPrimaryKeySelective(tbSeller);
    }

    @Override
    public void updateSellerPassword(UpdateSellerPasswordDto dto,String sellerId) {
        String pass = dto.getPass();
        String newPass = dto.getNewPass();
        String rePass = dto.getRePass();

        // 根据sellerId查询seller
        TbSeller seller = queryBySellerId(sellerId);
        //判断原密码是否正确
        String md5Pass = ShiroUtils.encryptPassword("md5", pass, seller.getSalt(), 7);
        if(!Objects.equals(md5Pass, seller.getPassword())){
            throw new BusinessException(PASSWORD_ERROR);
        }

        if(!Objects.equals(newPass, rePass)){
            throw new BusinessException(PASSWORD_NOT_EQUALS);
        }

        // 新密码加密
        String md5NewPass = ShiroUtils.encryptPassword("md5", newPass, seller.getSalt(), 7);
        seller.setPassword(md5NewPass);

        tbSellerMapper.updateByPrimaryKeySelective(seller);
    }

    @Override
    public void sellerRegister(Map<String, String> map) {
        // 非空校验
        String sellerId = map.get("sellerId");
        String password = map.get("password");
        if(StringUtils.isEmpty(sellerId) || StringUtils.isEmpty(password)){
            throw new BusinessException(USERNAME_PASSWORD_NOT_EMPTY);
        }

        // 根据sellerId查询，判断用户名是否存在
        TbSeller seller = queryBySellerId(sellerId);
        if(seller!=null){
            throw new BusinessException(USERNAME_EXIST);
        }
        String salt = ShiroUtils.generateSalt(16);
        // 密码加密
        String md5Password = ShiroUtils.encryptPassword("md5", password, salt, 7);


        TbSeller tbSeller = new TbSeller();
        tbSeller.setSellerId(sellerId);
        tbSeller.setPassword(md5Password);
        tbSeller.setSalt(salt);

        tbSellerMapper.insertSelective(tbSeller);
    }

}
