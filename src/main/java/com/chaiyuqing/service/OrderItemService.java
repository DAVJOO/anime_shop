package com.chaiyuqing.service;

import com.chaiyuqing.pojo.OrderItem;
import java.util.List;

public interface OrderItemService {
    /**
     * 新增一条订单明细。
     */
    int addOrderItem(OrderItem orderItem);

    /**
     * 根据订单ID查询其明细列表。
     */
    List<OrderItem> getItemsByOrderId(Integer orderId);
}
