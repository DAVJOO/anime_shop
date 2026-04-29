package com.chaiyuqing.service.impl;

import com.chaiyuqing.dao.OrderMapper;
import com.chaiyuqing.pojo.Order;
import com.chaiyuqing.service.OrderService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    // 查询全部订单
    @Override
    public List<Order> getAllOrders() {
        return orderMapper.getAllOrders();
    }

    @Override
    public PageInfo<Order> queryOrderPage(
            Integer pageNum,
            Integer pageSize,
            Integer orderId,
            String orderNumber,
            String customerName,
            String status,
            String startDate,
            String endDate
    ) {
        // 使用 PageHelper 对 MyBatis 查询结果做分页封装
        PageHelper.startPage(pageNum, pageSize);
        List<Order> orders = orderMapper.queryOrders(orderId, orderNumber, customerName, status, startDate, endDate);
        return new PageInfo<>(orders);
    }

    @Override
    public Order getOrderById(Integer orderId) {
        return orderMapper.getOrderById(orderId);
    }

    // 根据订单编号查询订单
    @Override
    public Order getOrderByOrderNumber(String orderNumber) {
        return orderMapper.getOrderByOrderNumber(orderNumber);
    }

    // 新增订单主记录
    @Override
    public int addOrder(Order order) {
        return orderMapper.addOrder(order);
    }

    // ================== 核心：带状态规则的修改 ==================
    @Override
    public int updateOrder(Order order) {
        if (order == null || order.getOrderId() == null || order.getStatus() == null) {
            return 0;
        }
        // 1. 查询数据库中原来的订单状态
        Order dbOrder = orderMapper.getOrderById(order.getOrderId());
        if (dbOrder == null || dbOrder.getStatus() == null) {
            return 0;
        }
        String oldStatus = dbOrder.getStatus();
        String newStatus = order.getStatus();

        // 已取消与已完成都不允许继续流转
        if ("已取消".equals(oldStatus) || "已完成".equals(oldStatus)) {
            return 0;
        }

        if (!isValidStatusTransition(oldStatus, newStatus)) {
            return 0;
        }

        // 保留不可修改字段
        order.setOrderNumber(dbOrder.getOrderNumber());
        order.setCreatedTime(dbOrder.getCreatedTime());

        // 合法则执行更新
        return orderMapper.updateOrder(order);
    }

    // ================== 逻辑删除：改为已取消 ==================
    @Override
    public int logicDeleteOrder(Integer orderId) {
        return orderMapper.logicDeleteOrder(orderId);
    }

    // 判断订单状态迁移是否合法
    private boolean isValidStatusTransition(String oldStatus, String newStatus) {
        if (newStatus == null || oldStatus == null) {
            return false;
        }
        if (oldStatus.equals(newStatus)) {
            return true;
        }
        switch (oldStatus) {
            // 业务状态机：待处理 -> 进行中/已取消 -> 已完成
            case "待处理":
                return "进行中".equals(newStatus) || "已取消".equals(newStatus);
            case "进行中":
                return "已完成".equals(newStatus) || "已取消".equals(newStatus);
            default:
                return false;
        }
    }
}