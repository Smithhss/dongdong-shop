package com.cjc.service.impl;

import com.cjc.mapper.DeptMapper;
import com.cjc.pojo.Dept;
import com.cjc.service.DeptService;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeptServiceImpl implements DeptService {

    @Autowired
    private DeptMapper deptMapper;

    @Override
    public List<Dept> queryAll() {

        /**
         * [{},{},{}]
         */
        // 所有数据
        List<Dept> depts = deptMapper.queryAll();

        // 我要的数据  ,@todo:  优化
        List<Dept> tree = new ArrayList<>();

        Map<Long, Dept> map = new HashMap<>();
        for (Dept dept : depts){
            map.put(dept.getId(), dept);
        }

        for (Dept dept : depts) {
            if(dept.getParentId()==null){ // 顶级父类
                tree.add(dept);
            }else{
                // dept1: dept的父类
                Dept dept1 = map.get(dept.getParentId());
                dept1.getChildren().add(dept);
            }

            /*else{  // 不是顶级，有父类
                for (Dept dept1 : depts) {
                    if(dept.getParentId().equals(dept1.getId())){
                        dept1.getChildren().add(dept);
                    }
                }
            }*/
        }
        return tree;
    }
}
