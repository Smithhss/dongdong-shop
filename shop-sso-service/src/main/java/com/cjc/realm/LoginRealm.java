package com.cjc.realm;

import com.cjc.api.OperatorApi;
import com.cjc.api.SellerApi;
import com.cjc.constant.SSOConstants;
import com.cjc.pojo.TbOperator;
import com.cjc.pojo.TbSeller;
import com.cjc.result.Result;
import com.cjc.usernamepasswordtoken.LoginUsernamePasswordToken;
import com.cjc.vo.TbOperatorVo;
import com.cjc.vo.TbSellerVo;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

public class LoginRealm extends AuthorizingRealm {

    @Autowired
    private OperatorApi operatorApi;

    @Autowired
    private SellerApi sellerApi;

    /**
     * 认证
     * @param authenticationToken
     * @return
     * @throws AuthenticationException
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {

        LoginUsernamePasswordToken usernamePasswordToken = (LoginUsernamePasswordToken)authenticationToken;
        String username = usernamePasswordToken.getUsername();
        SSOConstants type = usernamePasswordToken.getType();
        if(type == SSOConstants.OPERATOR){
            // 运营商操作
            Result<TbOperator> result = operatorApi.queryByUsername(username);
            TbOperator tbOperator = result.getData();
            if(tbOperator == null){
                return null;
            }

            TbOperatorVo tbOperatorVo = new TbOperatorVo();
            BeanUtils.copyProperties(tbOperator,tbOperatorVo);
            tbOperatorVo.setPasssword("");
            tbOperatorVo.setSalt("");

            SimpleAuthenticationInfo authenticationInfo = new SimpleAuthenticationInfo(
                    tbOperatorVo,
                    tbOperator.getPasssword(),
                    ByteSource.Util.bytes(tbOperator.getSalt()),
                    "loginRealm");

            return authenticationInfo;

        }else{
             // 商家操作
            Result<TbSeller> result = sellerApi.queryBySellerId(username);
            TbSeller seller = result.getData();
            if(seller == null){
                return null;
            }

            TbSellerVo tbSellerVo = new TbSellerVo();
            BeanUtils.copyProperties(seller,tbSellerVo);
            tbSellerVo.setPassword("");
            tbSellerVo.setSalt("");


            SimpleAuthenticationInfo authenticationInfo = new SimpleAuthenticationInfo(
                    tbSellerVo,
                    seller.getPassword(),
                    ByteSource.Util.bytes(seller.getSalt()),
                    "loginRealm");

            return authenticationInfo;
        }

    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        return null;
    }


}
