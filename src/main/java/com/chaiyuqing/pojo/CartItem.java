package com.chaiyuqing.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Anime anime;
    private Integer quantity;

    // 计算购物车条目小计：单价 * 数量
    public BigDecimal getSubtotal() {
        if (anime == null || anime.getPrice() == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return anime.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
