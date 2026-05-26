package com.cjc.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbTypeTemplate {
    private Long id;

    private String name;

    private String specIds;

    private String brandIds;

    private String customAttributeItems;


}