package com.cjc.service;

import com.cjc.dto.UserRegisterDto;
import com.cjc.pojo.TbUser;

public interface UserService {
    /**
     * 注册功能
     */
    void register(UserRegisterDto userRegisterDto);

    TbUser queryByUsername(String username);
}
