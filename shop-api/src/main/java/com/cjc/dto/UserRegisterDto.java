package com.cjc.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterDto {
    private String code;
    private String password;
    private String phone;
    private String repassword;
    private String username;

}
