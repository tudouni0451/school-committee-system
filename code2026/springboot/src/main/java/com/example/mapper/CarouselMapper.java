package com.example.mapper;

import com.example.entity.Carousel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarouselMapper {
        //增删改查
        int insert(Carousel carousel);

        int deleteById(Integer id);

        int updateById(Carousel carousel);
        Carousel selectById(Integer id);

        // 关联查询：接收Carousel对象（含taskName），返回带taskName的轮播图列表
        List<Carousel> selectAll(Carousel carousel);

        // 扩展：按家委ID查询（关联任务表的committee_id）
        List<Carousel> selectAllByCommitteeId(@Param("committeeId") Integer committeeId);
}