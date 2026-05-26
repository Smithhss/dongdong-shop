package com.cjc.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DetailVo implements java.io.Serializable{

    private Long itemId;
    private Long goodsId;
    private String title;
    private BigDecimal price;
    private Integer num;
    private BigDecimal totalFee;
    private String picPath;
    private String sellerId;
}
