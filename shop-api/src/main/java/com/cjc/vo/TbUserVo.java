package com.cjc.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TbUserVo {
    private Long id;

    private String username;

    private String password;

    private String salt;

    private String phone;

    private String email;

    private String nickName;

    private String headPic;

}