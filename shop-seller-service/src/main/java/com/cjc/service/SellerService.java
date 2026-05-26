package com.cjc.service;

import com.cjc.dto.UpdateSellerPasswordDto;
import com.cjc.pojo.TbSeller;

import java.util.Map;

public interface SellerService {

    TbSeller queryBySellerId(String sellerId);

    void updateSeller(TbSeller tbSeller);

    void updateSellerPassword(UpdateSellerPasswordDto dto,String sellerId);

    void sellerRegister(Map<String, String> map);
}
