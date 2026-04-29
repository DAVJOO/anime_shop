package com.chaiyuqing.dao;

import com.chaiyuqing.pojo.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    /**
     * 注册：新增用户。
     */
    int addUser(User user);

    /**
     * 登录：根据用户名查询用户。
     */
    User findUserByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户。
     */
    User findUserById(@Param("id") Integer id);

    /**
     * 更新用户配送地址文本字段。
     */
    int updateDeliveryAddresses(@Param("id") Integer id, @Param("deliveryAddresses") String deliveryAddresses);
}