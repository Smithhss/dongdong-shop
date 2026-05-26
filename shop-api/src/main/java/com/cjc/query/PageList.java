package com.cjc.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageList<T> {

    // 总条数
    private Long total = 0l;

    // 当前页数据
    private List<T> rows = new ArrayList<>();
}
