package com.chaiyuqing.dao;

import com.chaiyuqing.pojo.OrderItem;
import java.util.List;

public interface OrderItemMapper {
    /**
     * 新增订单明细。
     */
    int addOrderItem(OrderItem orderItem);

    /**
     * 根据订单ID查询订单明细列表。
     */
    List<OrderItem> getItemsByOrderId(Integer orderId);
}
