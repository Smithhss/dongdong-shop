package com.cjc.usernamepasswordtoken;

import com.cjc.constant.SSOConstants;
import org.apache.shiro.authc.UsernamePasswordToken;

public class LoginUsernamePasswordToken extends UsernamePasswordToken {

    private SSOConstants type;

    public LoginUsernamePasswordToken() {

    }

    public LoginUsernamePasswordToken(String username, String password, SSOConstants type) {
        super(username, password);
        this.type = type;
    }

    public SSOConstants getType() {
        return type;
    }

    public void setType(SSOConstants type) {
        this.type = type;
    }
}
