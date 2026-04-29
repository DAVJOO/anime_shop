package com.chaiyuqing.service.impl;

import com.chaiyuqing.dao.AnimeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.chaiyuqing.pojo.Anime;
import com.chaiyuqing.service.AnimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnimeServiceImpl implements AnimeService {

    @Autowired
    private AnimeMapper animeMapper;

    // 查询全部动漫
    @Override
    public List<Anime> getAllAnimes() {
        return animeMapper.getAllAnimes();
    }

    // 按关键字查询动漫列表
    @Override
    public List<Anime> queryAnimeList(String keyword) {
        return animeMapper.queryAnimeByTitle(keyword);
    }

    // 按关键字分页查询动漫列表
    @Override
    public PageInfo<Anime> queryAnimePage(String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Anime> animes = animeMapper.queryAnimeByTitle(keyword);
        return new PageInfo<>(animes);
    }

    // 新增动漫
    @Override
    public int addAnime(Anime anime) {
        return animeMapper.addAnime(anime);
    }

    // 删除动漫
    @Override
    public int deleteAnime(int id) {
        return animeMapper.deleteAnime(id);
    }

    // 查询动漫详情
    @Override
    public Anime getAnime(int id) {
        return animeMapper.getAnime(id);
    }

    // 更新动漫信息
    @Override
    public int updateAnime(Anime anime) {
        return animeMapper.updateAnime(anime);
    }

    // 库存充足时执行扣减
    @Override
    public boolean decreaseStockIfEnough(Integer animeId, Integer quantity) {
        if (animeId == null || quantity == null || quantity <= 0) {
            return false;
        }
        return animeMapper.decreaseStockIfEnough(animeId, quantity) > 0;
    }

    // 回补库存
    @Override
    public boolean increaseStock(Integer animeId, Integer quantity) {
        if (animeId == null || quantity == null || quantity <= 0) {
            return false;
        }
        return animeMapper.increaseStock(animeId, quantity) > 0;
    }
}