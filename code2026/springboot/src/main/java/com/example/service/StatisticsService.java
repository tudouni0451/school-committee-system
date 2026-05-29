package com.example.service;

import com.example.mapper.StatisticsMapper;
import com.example.vo.CommitteeActivityVO;
import com.example.vo.ParentContributionVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StatisticsService {

    @Resource
    private StatisticsMapper statisticsMapper;

    public List<ParentContributionVO> getParentContributions(Integer committeeId, Integer year, Integer month, Integer teacherId) {
        return statisticsMapper.selectParentContributions(committeeId, year, month, teacherId);
    }

    public List<CommitteeActivityVO> getCommitteeActivities(Integer teacherId, Integer year, Integer month) {
        return statisticsMapper.selectCommitteeActivities(teacherId, year, month);
    }

    public List<ParentContributionVO> getAdminParentContributions(Integer committeeId, Integer year, Integer month) {
        return statisticsMapper.selectAdminParentContributions(committeeId, year, month);
    }

    public List<CommitteeActivityVO> getAdminCommitteeActivities(Integer year, Integer month) {
        return statisticsMapper.selectAdminCommitteeActivities(year, month);
    }
}