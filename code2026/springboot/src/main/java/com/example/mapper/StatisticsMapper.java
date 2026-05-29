package com.example.mapper;

import com.example.vo.CommitteeActivityVO;
import com.example.vo.ParentContributionVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface StatisticsMapper {

    List<ParentContributionVO> selectParentContributions(@Param("committeeId") Integer committeeId,
                                                         @Param("year") Integer year,
                                                         @Param("month") Integer month,
                                                         @Param("teacherId") Integer teacherId);

    List<CommitteeActivityVO> selectCommitteeActivities(@Param("teacherId") Integer teacherId,
                                                        @Param("year") Integer year,
                                                        @Param("month") Integer month);
    // 管理员端：家长贡献统计（不加 teacherId 权限）
    List<ParentContributionVO> selectAdminParentContributions(@Param("committeeId") Integer committeeId,
                                                              @Param("year") Integer year,
                                                              @Param("month") Integer month);

    // 管理员端：家委活跃度统计（不加 teacherId 权限）
    List<CommitteeActivityVO> selectAdminCommitteeActivities(@Param("year") Integer year,
                                                             @Param("month") Integer month);
}