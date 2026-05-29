package com.example.controller;

import com.example.common.Result;
import com.example.entity.Carousel;
import com.example.service.CarouselService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carousel") //接口前缀 所有接口路径都以/carousel开头
public class CarouselController {

    @Resource
    private CarouselService carouselService;

    /**
     * 新增轮播图接口
     * 将前端发送的JSON请求体自动绑定到Carousel 对象
     * @param carousel
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody Carousel carousel) {
        carouselService.add(carousel);
        return Result.success();
    }

    /**
     * 删除轮播图接口
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        carouselService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改轮播图接口
     * @param carousel
     * @return
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Carousel carousel) {
        carouselService.updateById(carousel);
        return Result.success();
    }

    /**
     * 根据ID查询单个轮播图
     * @param id
     * @return
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Carousel carousel = carouselService.selectById(id);
        return Result.success(carousel);
    }

    /**
     * 查询所有轮播图（支持按家委 ID 过滤）
     * 可选参数，无则查询所有
     * @param committeeId
     * @return
     */
    @GetMapping("/selectAll")
    public Result selectAll(@RequestParam(required = false) Integer committeeId) {
        // 支持按家委ID过滤轮播图（关联任务表的committee_id）
        try {
            List<Carousel> list;
            if (committeeId != null) {
                list = carouselService.selectAllByCommitteeId(committeeId);
            } else {
                list = carouselService.selectAll(new Carousel());
            }
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }


    /**
     * 分页查询轮播图
     * @param carousel
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/selectPage")
    public Result selectPage(Carousel carousel,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Carousel> page = carouselService.selectPage(carousel, pageNum, pageSize);
        return Result.success(page); // 返回分页数据（含taskName）
    }
}