package com.chaiyuqing.service.impl;

import com.chaiyuqing.dao.UserMapper;
import com.chaiyuqing.pojo.User;
import com.chaiyuqing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    // 注册用户：先查重用户名，再写入数据库
    @Override
    public boolean register(User user) {
        // 先判断用户名是否已存在
        User existUser = userMapper.findUserByUsername(user.getUsername());
        if (existUser != null) {
            return false; // 用户名已存在，注册失败
        }
        int rows = userMapper.addUser(user);
        return rows > 0;
    }

    // 登录校验：按用户名查库并校验密码
    @Override
    public User login(String username, String password) {
        User user = userMapper.findUserByUsername(username);
        // 校验密码（实际项目建议加密存储，这里先做明文演示）
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null; // 登录失败
    }

    // 读取并拆分用户地址文本为地址列表
    @Override
    public List<String> getDeliveryAddressList(User user) {
        List<String> addressList = new ArrayList<>();
        if (user == null || user.getDeliveryAddresses() == null) {
            return addressList;
        }
        String raw = user.getDeliveryAddresses().trim();
        if (raw.isEmpty()) {
            return addressList;
        }
        // 兼容历史数据：换行、中文分号、英文分号、竖线都作为地址分隔符
        String[] parts = raw.split("\\r?\\n|；|;|\\|");
        if (parts.length == 1 && raw.contains(" ")) {
            // 兜底兼容：极早期错误数据可能用空格拼接
            parts = raw.split("\\s+");
        }
        for (String part : parts) {
            if (part != null && !part.trim().isEmpty()) {
                addressList.add(part.trim());
            }
        }
        return addressList;
    }

    // 新增配送地址：去重后写回
    @Override
    public boolean addDeliveryAddress(Integer userId, String address) {
        if (userId == null || address == null || address.trim().isEmpty()) {
            return false;
        }
        User dbUser = userMapper.findUserById(userId);
        if (dbUser == null) {
            return false;
        }
        String cleanAddress = address.trim();
        List<String> current = getDeliveryAddressList(dbUser);
        // 去重：相同地址不重复写入
        for (String item : current) {
            if (item.equals(cleanAddress)) {
                return true;
            }
        }
        current.add(cleanAddress);
        String merged = String.join("\n", current);
        return userMapper.updateDeliveryAddresses(userId, merged) > 0;
    }

    // 删除配送地址：按索引移除后写回
    @Override
    public boolean deleteDeliveryAddress(Integer userId, Integer index) {
        if (userId == null || index == null || index < 0) {
            return false;
        }
        User dbUser = userMapper.findUserById(userId);
        if (dbUser == null) {
            return false;
        }
        List<String> current = getDeliveryAddressList(dbUser);
        if (index >= current.size()) {
            return false;
        }
        current.remove((int) index);
        String merged = String.join("\n", current);
        return userMapper.updateDeliveryAddresses(userId, merged) > 0;
    }
}