package com.cjc.pojo;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Dept {

    private Long id;
    private String name;
    private String dirPath;
    private Long parentId;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Dept> children = new ArrayList<>();

}
