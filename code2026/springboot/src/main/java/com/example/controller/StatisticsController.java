package com.example.controller;

import com.example.common.Result;
import com.example.service.StatisticsService;
import com.example.vo.CommitteeActivityVO;
import com.example.vo.ParentContributionVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 家长贡献统计
     * @param committeeId
     * @param year
     * @param month
     * @param teacherId
     * @return
     */
    @GetMapping("/contributions")
    public Result getContributions(@RequestParam Integer committeeId,
                                   @RequestParam Integer year,
                                   @RequestParam(required = false) Integer month,
                                   @RequestParam Integer teacherId) {
        try {
            //每个VO包含家长姓名、完成任务数量、总工作量、获得的评分等字段
            List<ParentContributionVO> list = statisticsService.getParentContributions(committeeId, year, month, teacherId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 家委会活跃度统计
     * （教师查看自己管理的家委会）
     * java
     * @param year
     * @param month
     * @param teacherId
     * @return
     */
    @GetMapping("/committeeActivity")
    public Result getCommitteeActivity(@RequestParam Integer year,
                                       @RequestParam(required = false) Integer month,
                                       @RequestParam Integer teacherId) {
        try {
            List<CommitteeActivityVO> list = statisticsService.getCommitteeActivities(teacherId, year, month);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 管理员查看任意家委会的家长贡献统计
     * @param committeeId
     * @param year
     * @param month
     * @return
     */
    @GetMapping("/admin/contributions")
    public Result adminContributions(@RequestParam Integer committeeId,
                                     @RequestParam Integer year,
                                     @RequestParam(required = false) Integer month) {
        try {
            List<ParentContributionVO> list = statisticsService.getAdminParentContributions(committeeId, year, month);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }


    /**
     * 管理员查看所有家委会的活跃度统计
     * @param year
     * @param month
     * @return
     */
    @GetMapping("/admin/committeeActivity")
    public Result adminCommitteeActivity(@RequestParam Integer year,
                                         @RequestParam(required = false) Integer month) {
        try {
            List<CommitteeActivityVO> list = statisticsService.getAdminCommitteeActivities(year, month);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}