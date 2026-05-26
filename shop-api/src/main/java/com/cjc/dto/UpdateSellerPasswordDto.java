package com.cjc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSellerPasswordDto {

    private String pass;
    private String newPass;
    private String rePass;
}
