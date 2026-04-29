package com.chaiyuqing.service;

import com.chaiyuqing.pojo.User;

import java.util.List;

public interface UserService {
    /**
     * 注册用户。
     */
    boolean register(User user);

    /**
     * 用户登录校验。
     */
    User login(String username, String password);

    /**
     * 读取并拆分用户配送地址列表。
     */
    List<String> getDeliveryAddressList(User user);

    /**
     * 新增一条配送地址。
     */
    boolean addDeliveryAddress(Integer userId, String address);

    /**
     * 按索引删除配送地址。
     */
    boolean deleteDeliveryAddress(Integer userId, Integer index);
}