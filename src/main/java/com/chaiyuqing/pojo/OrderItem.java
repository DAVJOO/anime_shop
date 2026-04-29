package com.chaiyuqing.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    private Integer id;
    private Integer orderId;
    private Integer animeId;
    private String animeTitle;
    private BigDecimal animePrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private String animeCover;
}
