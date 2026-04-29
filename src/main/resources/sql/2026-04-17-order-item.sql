-- 订单明细表：用于记录每张订单里购买了哪些动漫
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `order_id` INT NOT NULL,
  `anime_id` INT NULL,
  `anime_title` VARCHAR(255) NOT NULL,
  `anime_price` DECIMAL(10,2) NOT NULL,
  `quantity` INT NOT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL,
  `anime_cover` VARCHAR(512) NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_order_item_order_id` (`order_id`),
  CONSTRAINT `fk_order_item_order`
    FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`)
    ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
