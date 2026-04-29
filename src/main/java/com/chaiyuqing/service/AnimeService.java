package com.chaiyuqing.service;

import com.github.pagehelper.PageInfo;
import com.chaiyuqing.pojo.Anime;

import java.util.List;

public interface AnimeService {
    /**
     * 查询全部动漫记录（不带筛选条件）。
     */
    List<Anime> getAllAnimes();

    /**
     * 按关键字查询动漫列表，关键字为空时返回全部。
     */
    List<Anime> queryAnimeList(String keyword);

    /**
     * 按关键字分页查询动漫列表。
     */
    PageInfo<Anime> queryAnimePage(String keyword, int pageNum, int pageSize);

    /**
     * 新增一条动漫记录。
     */
    int addAnime(Anime anime);

    /**
     * 根据主键删除动漫记录。
     */
    int deleteAnime(int id);

    /**
     * 根据主键查询单条动漫详情。
     */
    Anime getAnime(int id);

    /**
     * 更新动漫基础信息。
     */
    int updateAnime(Anime anime);

    /**
     * 库存充足时扣减库存，不足时返回 false。
     */
    boolean decreaseStockIfEnough(Integer animeId, Integer quantity);

    /**
     * 回补库存（常用于下单失败补偿）。
     */
    boolean increaseStock(Integer animeId, Integer quantity);
}