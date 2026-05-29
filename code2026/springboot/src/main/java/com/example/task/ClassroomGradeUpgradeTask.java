package com.example.task;

import com.example.entity.Classroom;
import com.example.mapper.ClassroomMapper;
import com.example.mapper.SystemConfigMapper;
import com.example.service.ClassroomService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@EnableScheduling
public class ClassroomGradeUpgradeTask {

    @Resource
    private ClassroomMapper classroomMapper;

    @Resource
    private SystemConfigMapper systemConfigMapper;

    /**
     * 每年6月1日凌晨2点执行年级升级
     * 因为6月是学期结束，学生升年级
     * cron: 秒 分 时 日 月 周
     * 0 0 2 1 6 ? 表示每年6月1日凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 1 6 ?")
    @Transactional
    public void upgradeGrades() {
        System.out.println("========== 开始执行年级升级任务 ==========");

        // 获取当前年份
        int currentYear = LocalDate.now().getYear();
        String graduateYear = currentYear + "届";

        // 获取所有班级
        List<Classroom> allClassrooms = classroomMapper.selectAll(null);

        for (Classroom classroom : allClassrooms) {
            String gradeLevel = classroom.getGradeLevel();

            // 跳过没有年级数字的班级
            if (gradeLevel == null) continue;

            int level = Integer.parseInt(gradeLevel);

            if (level < 6) {
                // 非毕业班：年级+1
                level++;
                String newGrade = convertNumberToChinese(level);
                classroom.setGrade(newGrade);
                classroom.setGradeLevel(String.valueOf(level));
                classroom.setIsGraduated(0);
                classroom.setGraduateYear(null);
            } else if (level == 6) {
                // 毕业班：标记为毕业，设置为"2025届"格式
                classroom.setIsGraduated(1);
                classroom.setGraduateYear(graduateYear);
                classroom.setGradeLevel("0"); // 0表示已毕业
            }

            // 更新展示名
            classroom.setDisplayName(generateDisplayName(classroom));
            classroomMapper.updateById(classroom);
        }

        System.out.println("========== 年级升级任务执行完成 ==========");
    }

    /**
     * 将数字转换为中文
     */
    private String convertNumberToChinese(int number) {
        switch (number) {
            case 1: return "一";
            case 2: return "二";
            case 3: return "三";
            case 4: return "四";
            case 5: return "五";
            case 6: return "六";
            default: return String.valueOf(number);
        }
    }

    /**
     * 生成展示名
     */
    private String generateDisplayName(Classroom classroom) {
        // 从数据库获取模板（这里简化处理，实际应该从system_config表获取）
        String template = "{grade}（{room}）班";

        if (classroom.getIsGraduated() == 1) {
            // 毕业班格式：2025届（3）班
            return classroom.getGraduateYear() + "（" + classroom.getRoom() + "）班";
        } else {
            // 非毕业班格式：根据模板生成
            return template
                    .replace("{grade}", classroom.getGrade())
                    .replace("{room}", classroom.getRoom());
        }
    }
}