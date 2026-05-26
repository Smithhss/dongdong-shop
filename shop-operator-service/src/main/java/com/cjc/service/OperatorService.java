package com.cjc.service;

import com.cjc.pojo.TbOperator;

public interface OperatorService {

    /**
     * 根据username查询
     */
    TbOperator queryByUsername(String username);
}
