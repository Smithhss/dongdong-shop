package com.cjc.service.impl;

import com.cjc.constants.AppConstants;
import com.cjc.dto.UserRegisterDto;
import com.cjc.exception.BusinessException;
import com.cjc.mapper.TbUserMapper;
import com.cjc.pojo.TbUser;
import com.cjc.pojo.TbUserExample;
import com.cjc.service.UserService;
import com.cjc.util.ShiroUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private TbUserMapper userMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void register(UserRegisterDto userRegisterDto) {

        String code = userRegisterDto.getCode();
        String phone = userRegisterDto.getPhone();
        String repassword = userRegisterDto.getRepassword();
        String password = userRegisterDto.getPassword();
        String username = userRegisterDto.getUsername();

        // 1. 非空
        if(StringUtils.isEmpty( code)
                || StringUtils.isEmpty(phone)
                || StringUtils.isEmpty(repassword)
                || StringUtils.isEmpty(password)
                || StringUtils.isEmpty(username)
        ){
            throw new BusinessException("参数不能为空");
        }

        // 2 两次密码是否一致
        if(!Objects.equals(password, repassword)){
            throw new BusinessException("两次密码不一致");
        }

        // 3. 账号，或者手机号是否已存在
        TbUser user = userMapper.selectByUsernameOrPhone(username, phone);
        if(user!=null){
            throw new BusinessException("用户名或者手机号已存在");
        }

        // 4. 验证码是否过期
        String key = String.format(AppConstants.REGISTER_KEY,phone);
        Object obj = redisTemplate.opsForValue().get(key);
        if(obj==null){
            throw new BusinessException("验证码已过期");
        }

        // 5, 验证码是否正确。
        String dbCode = obj.toString().split(":")[0];
        if(!Objects.equals(code, dbCode)){
            throw new BusinessException("验证码输入错误，请重新输入");
        }

        // 6. 注册
        String salt = ShiroUtils.generateSalt(16);
        // 密码加密
        String dbPassword = ShiroUtils.encryptPassword("md5", password, salt, 7);

        TbUser tbUser = new TbUser();
        tbUser.setUsername( username);
        tbUser.setPassword(dbPassword);
        tbUser.setSalt( salt);
        tbUser.setPhone( phone);
        tbUser.setCreated(new Date());
        tbUser.setUpdated(new Date());

        userMapper.insertSelective(tbUser);

        // 删除验证码
        redisTemplate.delete(key);
    }

    @Override
    public TbUser queryByUsername(String username) {

        TbUser tb = userMapper.selectByUsernameOrEmailOrPhone(username);

        return tb;
    }
}
