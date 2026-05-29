package com.example.mapper;

import com.example.entity.SystemConfig;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SystemConfigMapper {
    SystemConfig selectByKey(@Param("configKey") String configKey);
    int updateByKey(SystemConfig systemConfig);
    int insert(SystemConfig systemConfig);
    List<SystemConfig> selectAll();
}