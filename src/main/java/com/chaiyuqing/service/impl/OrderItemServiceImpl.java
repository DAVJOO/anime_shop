package com.chaiyuqing.service.impl;

import com.chaiyuqing.dao.OrderItemMapper;
import com.chaiyuqing.pojo.OrderItem;
import com.chaiyuqing.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderItemMapper orderItemMapper;

    // 新增订单明细
    @Override
    public int addOrderItem(OrderItem orderItem) {
        return orderItemMapper.addOrderItem(orderItem);
    }

    // 根据订单ID查询订单明细列表
    @Override
    public List<OrderItem> getItemsByOrderId(Integer orderId) {
        return orderItemMapper.getItemsByOrderId(orderId);
    }
}
