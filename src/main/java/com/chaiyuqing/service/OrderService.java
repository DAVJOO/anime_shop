package com.chaiyuqing.service;

import com.chaiyuqing.pojo.Order;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface OrderService {
    /**
     * 查询全部订单。
     */
    List<Order> getAllOrders();

    /**
     * 按条件分页查询订单。
     */
    PageInfo<Order> queryOrderPage(
            Integer pageNum,
            Integer pageSize,
            Integer orderId,
            String orderNumber,
            String customerName,
            String status,
            String startDate,
            String endDate
    );

    /**
     * 根据订单ID查询订单。
     */
    Order getOrderById(Integer orderId);

    /**
     * 根据订单编号查询订单。
     */
    Order getOrderByOrderNumber(String orderNumber);

    /**
     * 新增订单主记录。
     */
    int addOrder(Order order);

    /**
     * 更新订单（包含状态规则校验）。
     */
    int updateOrder(Order order); // 带状态校验

    /**
     * 逻辑删除订单（将状态置为已取消）。
     */
    int logicDeleteOrder(Integer orderId); // 逻辑删除
}