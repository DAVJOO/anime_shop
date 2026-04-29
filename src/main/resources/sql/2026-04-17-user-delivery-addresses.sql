-- 为 user 表新增配送地址列（多个地址用换行分隔）
ALTER TABLE `user`
ADD COLUMN `delivery_addresses` TEXT NULL COMMENT '多个配送地址，换行分隔';
