package com.chaiyuqing.dao;

import com.chaiyuqing.pojo.Order;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface OrderMapper {
    /**
     * 查询全部订单。
     */
    List<Order> getAllOrders();

    /**
     * 按多条件动态查询订单。
     */
    List<Order> queryOrders(
            @Param("orderId") Integer orderId,
            @Param("orderNumber") String orderNumber,
            @Param("customerName") String customerName,
            @Param("status") String status,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 按订单编号查询订单。
     */
    Order getOrderByOrderNumber(@Param("orderNumber") String orderNumber);

    /**
     * 按订单ID查询订单。
     */
    Order getOrderById(Integer orderId);

    /**
     * 新增订单主记录。
     */
    int addOrder(Order order);

    /**
     * 更新订单。
     */
    int updateOrder(Order order);

    /**
     * 逻辑删除订单（更新为已取消）。
     */
    int logicDeleteOrder(Integer orderId);
}