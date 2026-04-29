package com.chaiyuqing.dao;

import com.chaiyuqing.pojo.Anime;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AnimeMapper {
    /**
     * 查询全部动漫。
     */
    List<Anime> getAllAnimes();

    /**
     * 按标题关键字模糊查询动漫。
     */
    List<Anime> queryAnimeByTitle(@Param("keyword") String keyword);

    /**
     * 新增动漫。
     */
    int addAnime(Anime anime);

    /**
     * 根据主键删除动漫。
     */
    int deleteAnime(int id);

    /**
     * 根据主键查询动漫。
     */
    Anime getAnime(int id);

    /**
     * 更新动漫信息。
     */
    int updateAnime(Anime anime);
    // 原子扣库存：只有库存充足时才会扣减成功（返回1）
    int decreaseStockIfEnough(@Param("id") Integer id, @Param("quantity") Integer quantity);
    // 库存回补：用于订单创建失败时的补偿
    int increaseStock(@Param("id") Integer id, @Param("quantity") Integer quantity);
}