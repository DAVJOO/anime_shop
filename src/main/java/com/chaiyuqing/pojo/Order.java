package com.chaiyuqing.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Integer orderId;          // 订单ID
    private String orderNumber;       // 订单编号（不可改）
    private String customerName;      // 客户姓名
    private String customerPhone;     // 客户电话
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date orderDate;           // 订单日期
    private BigDecimal totalAmount;   // 总金额
    private String status;            // 状态：待处理/进行中/已完成/已取消
    private String paymentMethod;     // 支付方式
    private String deliveryAddress;   // 配送地址
    private String notes;             // 备注
    private Date createdTime;         // 创建时间（不可改）
    private Date updatedTime;         // 更新时间
}