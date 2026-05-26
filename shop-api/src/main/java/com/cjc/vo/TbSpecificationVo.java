package com.cjc.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TbSpecificationVo {
    private Long id;

    private String specName;

    private List<TbSpecificationOptionVo> options = new ArrayList<>();

}