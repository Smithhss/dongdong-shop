package com.cjc.realm;

import com.cjc.api.OperatorApi;
import com.cjc.api.SellerApi;
import com.cjc.pojo.TbOperator;
import com.cjc.pojo.TbSeller;
import com.cjc.pojo.TbUser;
import com.cjc.result.Result;
import com.cjc.service.UserService;
import com.cjc.vo.TbOperatorVo;
import com.cjc.vo.TbSellerVo;
import com.cjc.vo.TbUserVo;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

public class UserRealm extends AuthorizingRealm {

    @Autowired
    private UserService userService;

    /**
     * 认证
     *
     * @param authenticationToken
     * @return
     * @throws AuthenticationException
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {

        UsernamePasswordToken usernamePasswordToken = (UsernamePasswordToken) authenticationToken;
        String username = usernamePasswordToken.getUsername();

        // 运营商操作
        TbUser user = userService.queryByUsername(username);

        if (user == null) {
            return null;
        }

        TbUserVo tbUserVo = new TbUserVo();
        BeanUtils.copyProperties(user, tbUserVo);
        tbUserVo.setSalt("");
        tbUserVo.setPassword("");

        SimpleAuthenticationInfo authenticationInfo = new SimpleAuthenticationInfo(
                tbUserVo,
                user.getPassword(),
                ByteSource.Util.bytes(user.getSalt()),
                "userRealm");

        return authenticationInfo;
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        return null;
    }


}
