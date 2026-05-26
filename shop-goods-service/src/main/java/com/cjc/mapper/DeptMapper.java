package com.cjc.mapper;

import com.cjc.pojo.Dept;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DeptMapper {
    @Select("select id, name, parent_id parentId, dir_path dirPath from t_department")
    List<Dept> queryAll();
}
