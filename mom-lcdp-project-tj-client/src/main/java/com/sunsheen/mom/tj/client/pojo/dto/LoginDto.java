package com.sunsheen.mom.tj.client.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宁夏应急登录参数
 * @author ws
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDto {
    /**
     * 账号
     */
    private String account;
    /**
     * 密码
     */
    private String password;
}
