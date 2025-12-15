package com.gaokao.recommend.controller;

import com.gaokao.recommend.model.ApiResponse;
import com.gaokao.recommend.model.Recommendation;
import com.gaokao.recommend.model.Student;
import com.gaokao.recommend.service.ExcelExportService;
import com.gaokao.recommend.service.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@CrossOrigin(origins = "*")
@Slf4j
public class RecommendController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private ExcelExportService excelExportService;

    @PostMapping("/single")
    public ApiResponse<List<Recommendation>> recommendSingle(@RequestBody Student student,
                                                             @RequestParam(defaultValue = "true") boolean useAi) {
        try {
            log.info("接收到考生推荐请求: {}", student);

            List<Recommendation> recommendations = recommendationService.generateRecommendations(student, useAi);

            return ApiResponse.success(recommendations);
        } catch (Exception e) {
            log.error("生成推荐失败", e);
            return ApiResponse.error("生成推荐失败: " + e.getMessage());
        }
    }

    @PostMapping("/export/excel")
    public ResponseEntity<InputStreamResource> exportToExcel(@RequestBody Student student,
                                                             @RequestParam(defaultValue = "true") boolean useAi) {
        try {
            log.info("接收到Excel导出请求: {}", student.getName());

            // 生成推荐
            List<Recommendation> recommendations = recommendationService.generateRecommendations(student, useAi);

            // 生成Excel
            ByteArrayInputStream in = excelExportService.generateExcel(student, recommendations);

            // 设置响应头
            String fileName = "浙江省志愿推荐_" + student.getName() + "_" + student.getScore() + "分.xlsx";
            String encodedFileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFileName + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(new InputStreamResource(in));

        } catch (Exception e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    @GetMapping("/test")
    public ApiResponse<String> test() {
        return ApiResponse.success("高考志愿推荐系统API运行正常");
    }

    @PostMapping("/demo")
    public ApiResponse<List<Recommendation>> demo() {
        try {
            // 创建演示用的考生数据
            Student demoStudent = Student.builder()
                    .name("演示考生")
                    .score(600)
                    .rank(45000)
                    .selectedSubjects(List.of("物理", "化学", "技术"))
                    .preferredRegions(List.of("浙江", "上海", "江苏"))
                    .preferredMajors(List.of("计算机科学与技术", "软件工程", "人工智能"))
                    .preferredSchoolTypes(List.of("本科", "公办"))
                    .maxTuition(25000)
                    .acceptAdjustment(true)
                    .riskAttitude("balanced")
                    .priorityOrder("专业优先")
                    .personalTags(List.of("喜欢编程", "希望在大城市学习"))
                    .build();

            List<Recommendation> recommendations = recommendationService.generateRecommendations(demoStudent, false);

            return ApiResponse.success(recommendations);
        } catch (Exception e) {
            log.error("演示请求失败", e);
            return ApiResponse.error("演示失败: " + e.getMessage());
        }
    }
}