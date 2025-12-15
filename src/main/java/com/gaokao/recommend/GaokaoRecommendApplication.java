package com.gaokao.recommend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@Slf4j
public class GaokaoRecommendApplication {
    public static void main(String[] args) {
        SpringApplication.run(GaokaoRecommendApplication.class, args);
        log.info("高考志愿推荐系统启动成功！");
        log.info("API地址: http://localhost:8080");
        log.info("测试接口: http://localhost:8080/api/recommend/test");
        log.info("演示接口: http://localhost:8080/api/recommend/demo");
    }
}