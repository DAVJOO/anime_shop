package com.chaiyuqing.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;       // 用户编号
    private String username;  // 用户名
    private String password;  // 密码
    private String tel;       // 电话号码
    private String email;     // 邮箱
    private String deliveryAddresses; // 多个配送地址，使用换行分隔
}