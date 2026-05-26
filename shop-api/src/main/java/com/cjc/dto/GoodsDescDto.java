package com.cjc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsDescDto {

    private String introduction;
    private String packageList;
    private String saleService;

}
