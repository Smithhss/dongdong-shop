package com.cjc.pojo;

import jakarta.annotation.security.DenyAll;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TbGoods {

    // 状态 0未审核 1审核通过 2审核未通过
    public static final String STATUS_NOT_AUDIT = "0";
    public static final String STATUS_AUDIT_PASS = "1";
    public static final String STATUS_AUDIT_NOT_PASS = "2";

    // 上下架
    public static final String MARKETABLE_UP = "1";
    public static final String MARKETABLE_DOWN = "0";

    private Long id;

    private String sellerId;

    private String goodsName;

    private Long defaultItemId;

    private String auditStatus;

    private String isMarketable;

    private Long brandId;

    private String caption;

    private Long category1Id;

    private Long category2Id;

    private Long category3Id;

    private String smallPic;

    private BigDecimal price;

    private Long typeTemplateId;

    private String isEnableSpec;

    private String isDelete;
}