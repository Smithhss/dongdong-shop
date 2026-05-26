package com.cjc.mapper;

import java.util.List;

import com.cjc.pojo.TbUser;
import com.cjc.pojo.TbUserExample;
import org.apache.ibatis.annotations.Param;

public interface TbUserMapper {
    int countByExample(TbUserExample example);

    int deleteByExample(TbUserExample example);

    int deleteByPrimaryKey(Long id);

    int insert(TbUser record);

    int insertSelective(TbUser record);

    List<TbUser> selectByExample(TbUserExample example);

    TbUser selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") TbUser record, @Param("example") TbUserExample example);

    int updateByExample(@Param("record") TbUser record, @Param("example") TbUserExample example);

    int updateByPrimaryKeySelective(TbUser record);

    int updateByPrimaryKey(TbUser record);

    /**
     * 根据用户名或者手机号查询用户
     * @param username
     * @param phone
     * @return
     */
    TbUser selectByUsernameOrPhone(@Param("username") String username, @Param("phone") String phone);

    /**
     * 根据用户名或者邮箱或者手机号查询用户
     * @param username
     * @return
     */
    TbUser selectByUsernameOrEmailOrPhone(String username);
}