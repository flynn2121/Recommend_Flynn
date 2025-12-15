package com.gaokao.recommend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiResponse {
    @JsonProperty("recommendations")
    private List<AiRecommendation> recommendations;

    @JsonProperty("analysis")
    private Analysis analysis;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AiRecommendation {
        private Integer 序号;
        private String 学校名称;
        private String 专业名称;
        private String 录取概率;
        private String 风险等级;
        private String 推荐理由;
        private String 匹配度评分;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Analysis {
        @JsonProperty("冲的数量")
        private Integer chongCount;

        @JsonProperty("稳的数量")
        private Integer wenCount;

        @JsonProperty("保的数量")
        private Integer baoCount;

        @JsonProperty("总体建议")
        private String overallAdvice;
    }
}