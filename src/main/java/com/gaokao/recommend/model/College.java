package com.gaokao.recommend.model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class College {
    private String code;
    private String name;
    private String province;
    private String city;
    private String type;
    private Integer minScore2023;
    private Integer minRank2023;
    private Integer tuition;
    private Integer years;
    private List<String> subjectRequirements;

    public College(String code, String name, String province, String city,
                   String type, Integer minScore2023, Integer minRank2023) {
        this.code = code;
        this.name = name;
        this.province = province;
        this.city = city;
        this.type = type;
        this.minScore2023 = minScore2023;
        this.minRank2023 = minRank2023;
    }
}