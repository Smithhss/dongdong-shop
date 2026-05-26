package com.cjc.dto;

import com.cjc.pojo.TbSpecificationOption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecAndOptionDto {

    private Long id;

    private String specName;

    List<TbSpecificationOption> options = new ArrayList<>();
}
