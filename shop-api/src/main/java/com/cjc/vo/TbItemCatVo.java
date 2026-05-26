package com.cjc.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TbItemCatVo {
    private Long id;

    private Long parentId;

    //  不要最后一级的空集合对象
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<TbItemCatVo> children = new ArrayList<>();

    private String name;

    private Long typeId;

    private String parentPath;

}