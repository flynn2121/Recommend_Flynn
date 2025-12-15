package com.gaokao.recommend.controller;

import com.gaokao.recommend.model.ApiResponse;
import com.gaokao.recommend.model.Student;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@Slf4j
public class TestController {

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> healthCheck() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("service", "Gaokao Recommendation System");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(healthInfo);
    }

    @GetMapping("/lombok")
    public ApiResponse<String> testLombok() {
        // 测试Lombok是否正常工作
        Student testStudent = Student.builder()
                .name("测试学生")
                .score(650)
                .rank(10000)
                .build();

        log.info("Lombok测试对象: {}", testStudent);

        if (testStudent.getName() != null && testStudent.getScore() != null) {
            return ApiResponse.success("Lombok功能正常！测试对象: " + testStudent);
        } else {
            return ApiResponse.error("Lombok功能异常");
        }
    }

    @GetMapping("/student")
    public ApiResponse<Student> testStudent() {
        // 测试Student类的构建器和getter方法
        Student student = Student.builder()
                .name("王小明")
                .score(620)
                .rank(38000)
                .preferredMajors(new java.util.ArrayList<>(java.util.Arrays.asList("计算机科学与技术", "软件工程")))
                .preferredRegions(new java.util.ArrayList<>(java.util.Arrays.asList("浙江", "上海")))
                .build();

        return ApiResponse.success(student);
    }
}