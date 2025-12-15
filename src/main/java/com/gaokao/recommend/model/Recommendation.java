package com.gaokao.recommend.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recommendation {
    private Integer sequence;
    private String schoolName;
    private String majorName;
    private String province;
    private String city;
    private String schoolType;
    private String aiProbability;
    private String actualProbability;
    private String riskLevel;
    private Integer minScore2023;
    private Integer minRank2023;
    private Integer scoreDifference;
    private String matchScore;
    private String recommendationReason;
    private String suggestion;
}