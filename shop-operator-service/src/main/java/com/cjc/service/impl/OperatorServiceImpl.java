package com.cjc.service.impl;

import com.cjc.mapper.TbOperatorMapper;
import com.cjc.pojo.TbOperator;
import com.cjc.pojo.TbOperatorExample;
import com.cjc.service.OperatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperatorServiceImpl implements OperatorService {

    @Autowired
    private TbOperatorMapper tbOperatorMapper;

    @Override
    public TbOperator queryByUsername(String username) {

        TbOperatorExample tbOperatorExample = new TbOperatorExample();
        tbOperatorExample.createCriteria().andUsernameEqualTo( username);

        List<TbOperator> tbOperators = tbOperatorMapper.selectByExample(tbOperatorExample);
        if (tbOperators != null && tbOperators.size() > 0) {
            return tbOperators.get(0);
        }

        return null;
    }
}
