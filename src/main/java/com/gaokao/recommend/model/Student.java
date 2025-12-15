package com.gaokao.recommend.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Student {
    @Builder.Default
    private String name = "张三";

    @Builder.Default
    private Integer score = 600;

    @Builder.Default
    private Integer rank = 50000;

    @Builder.Default
    private String subjectType = "物理";

    @Builder.Default
    private List<String> selectedSubjects = new ArrayList<String>() {{
        add("物理");
        add("化学");
        add("技术");
    }};

    @Builder.Default
    private List<String> preferredRegions = new ArrayList<String>() {{
        add("浙江");
        add("上海");
        add("江苏");
    }};

    @Builder.Default
    private List<String> preferredMajors = new ArrayList<String>() {{
        add("计算机类");
        add("电子信息类");
    }};

    @Builder.Default
    private List<String> preferredSchoolTypes = new ArrayList<String>() {{
        add("本科");
    }};

    @Builder.Default
    private Integer maxTuition = 30000;

    @Builder.Default
    private Boolean acceptAdjustment = true;

    @Builder.Default
    private String riskAttitude = "balanced";

    @Builder.Default
    private String priorityOrder = "综合";

    @Builder.Default
    private List<String> personalTags = new ArrayList<>();

    // 自定义构造方法
    public Student(String name, Integer score, Integer rank) {
        this.name = name;
        this.score = score;
        this.rank = rank;

        // 设置默认值
        this.selectedSubjects = new ArrayList<>();
        this.selectedSubjects.add("物理");
        this.selectedSubjects.add("化学");
        this.selectedSubjects.add("技术");

        this.preferredRegions = new ArrayList<>();
        this.preferredRegions.add("浙江");
        this.preferredRegions.add("上海");
        this.preferredRegions.add("江苏");

        this.preferredMajors = new ArrayList<>();
        this.preferredMajors.add("计算机类");
        this.preferredMajors.add("电子信息类");

        this.preferredSchoolTypes = new ArrayList<>();
        this.preferredSchoolTypes.add("本科");

        this.personalTags = new ArrayList<>();
    }
}