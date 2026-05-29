package com.example.service;

import com.example.entity.Carousel;
import com.example.mapper.CarouselMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarouselService {

    @Resource
    private CarouselMapper carouselMapper;

    @CacheEvict(value = "carousel", allEntries = true)
    public void add(Carousel carousel) {
        carouselMapper.insert(carousel);
    }

    @CacheEvict(value = "carousel", allEntries = true)
    public void deleteById(Integer id) {
        carouselMapper.deleteById(id);
    }

    @CacheEvict(value = "carousel", allEntries = true)
    public void updateById(Carousel carousel) {
        carouselMapper.updateById(carousel);
    }

    public Carousel selectById(Integer id) {
        return carouselMapper.selectById(id);
    }

    @Cacheable(value = "carousel", key = "'all'")
    public List<Carousel> selectAll(Carousel carousel) {
        return carouselMapper.selectAll(carousel);
    }

    public PageInfo<Carousel> selectPage(Carousel carousel, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Carousel> list = carouselMapper.selectAll(carousel);
        return PageInfo.of(list);
    }

    @Cacheable(value = "carousel", key = "#committeeId")
    public List<Carousel> selectAllByCommitteeId(Integer committeeId) {
        return carouselMapper.selectAllByCommitteeId(committeeId);
    }
}