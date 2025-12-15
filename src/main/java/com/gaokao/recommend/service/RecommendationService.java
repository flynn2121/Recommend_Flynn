package com.gaokao.recommend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gaokao.recommend.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RecommendationService {

    @Autowired
    private DeepSeekService deepSeekService;

    private final ObjectMapper objectMapper;
    private final List<College> colleges;
    private final List<String> popularMajors;

    public RecommendationService() {
        this.objectMapper = new ObjectMapper();
        this.colleges = initializeColleges();
        this.popularMajors = initializePopularMajors();
    }

    private List<College> initializeColleges() {
        List<College> collegeList = new ArrayList<>();

        // 浙江院校
        collegeList.add(College.builder()
                .code("10335").name("浙江大学").province("浙江").city("杭州")
                .type("985/211").minScore2023(665).minRank2023(5000).build());

        collegeList.add(College.builder()
                .code("10337").name("浙江工业大学").province("浙江").city("杭州")
                .type("省重点").minScore2023(615).minRank2023(35000).build());

        collegeList.add(College.builder()
                .code("10336").name("杭州电子科技大学").province("浙江").city("杭州")
                .type("省重点").minScore2023(625).minRank2023(25000).build());

        collegeList.add(College.builder()
                .code("10338").name("浙江理工大学").province("浙江").city("杭州")
                .type("省重点").minScore2023(605).minRank2023(45000).build());

        collegeList.add(College.builder()
                .code("10346").name("杭州师范大学").province("浙江").city("杭州")
                .type("省重点").minScore2023(580).minRank2023(65000).build());

        collegeList.add(College.builder()
                .code("10341").name("宁波大学").province("浙江").city("宁波")
                .type("双一流").minScore2023(605).minRank2023(45000).build());

        collegeList.add(College.builder()
                .code("10343").name("温州医科大学").province("浙江").city("温州")
                .type("省重点").minScore2023(635).minRank2023(18000).build());

        // 上海院校
        collegeList.add(College.builder()
                .code("10248").name("上海交通大学").province("上海").city("上海")
                .type("985/211").minScore2023(695).minRank2023(300).build());

        collegeList.add(College.builder()
                .code("10246").name("复旦大学").province("上海").city("上海")
                .type("985/211").minScore2023(690).minRank2023(500).build());

        collegeList.add(College.builder()
                .code("10247").name("同济大学").province("上海").city("上海")
                .type("985/211").minScore2023(660).minRank2023(6000).build());

        // 江苏院校
        collegeList.add(College.builder()
                .code("10284").name("南京大学").province("江苏").city("南京")
                .type("985/211").minScore2023(680).minRank2023(1000).build());

        collegeList.add(College.builder()
                .code("10286").name("东南大学").province("江苏").city("南京")
                .type("985/211").minScore2023(655).minRank2023(8000).build());

        return collegeList;
    }

    private List<String> initializePopularMajors() {
        return Arrays.asList(
                "计算机科学与技术", "软件工程", "人工智能", "数据科学与大数据技术",
                "电子信息工程", "通信工程", "电气工程及其自动化", "自动化",
                "临床医学", "口腔医学", "金融学", "会计学", "法学",
                "汉语言文学", "英语", "数学与应用数学", "物理学"
        );
    }

    public List<Recommendation> generateRecommendations(Student student, boolean useAi) {
        log.info("开始为考生 {} 生成志愿推荐，分数: {}，位次: {}",
                student.getName(), student.getScore(), student.getRank());

        if (useAi && deepSeekService.isApiKeyConfigured()) {
            try {
                // 1. 生成提示词
                String prompt = createPrompt(student);

                // 2. 生成学生哈希用于缓存
                String studentHash = deepSeekService.generateStudentHash(student);

                // 3. 调用AI API
                String aiResponse = deepSeekService.getAiRecommendation(prompt, studentHash);

                if (aiResponse != null && !aiResponse.trim().isEmpty()) {
                    // 4. 解析AI响应
                    List<Recommendation> aiRecommendations = parseAiResponse(aiResponse, student);
                    if (!aiRecommendations.isEmpty()) {
                        log.info("AI推荐成功，共生成 {} 个推荐", aiRecommendations.size());
                        return aiRecommendations;
                    }
                }
            } catch (Exception e) {
                log.error("AI推荐失败，将使用本地算法: {}", e.getMessage(), e);
            }
        } else if (useAi) {
            log.warn("DeepSeek API密钥未配置，将使用本地推荐算法");
        }

        // 使用本地推荐
        List<Recommendation> localRecommendations = generateLocalRecommendations(student);
        log.info("本地推荐算法成功，共生成 {} 个推荐", localRecommendations.size());
        return localRecommendations;
    }

    private String createPrompt(Student student) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为浙江省高考考生生成志愿推荐。以下是考生信息和要求：\n\n");

        prompt.append("## 考生信息\n");
        prompt.append("- 姓名：").append(student.getName()).append("\n");
        prompt.append("- 高考总分：").append(student.getScore()).append("分\n");
        prompt.append("- 全省位次：").append(student.getRank()).append("名\n");
        prompt.append("- 选考科目：").append(String.join("、", student.getSelectedSubjects())).append("\n");
        prompt.append("- 一段线参考：495分\n\n");

        prompt.append("## 考生偏好\n");
        prompt.append("1. 地域偏好：").append(String.join("、", student.getPreferredRegions())).append("\n");
        prompt.append("2. 专业偏好：").append(String.join("、", student.getPreferredMajors())).append("\n");
        prompt.append("3. 学校类型：").append(String.join("、", student.getPreferredSchoolTypes())).append("\n");
        prompt.append("4. 最大学费：").append(student.getMaxTuition()).append("元/年\n");
        prompt.append("5. 风险偏好：").append(student.getRiskAttitude()).append("\n");
        prompt.append("6. 优先级：").append(student.getPriorityOrder()).append("\n");
        prompt.append("7. 个人标签：").append(String.join("、", student.getPersonalTags())).append("\n\n");

        prompt.append("## 可参考院校（2023年数据）\n");
        for (College college : colleges) {
            prompt.append("- ").append(college.getName())
                    .append("（").append(college.getProvince()).append(college.getCity())
                    .append("，").append(college.getType())
                    .append("，2023最低分：").append(college.getMinScore2023())
                    .append("，位次：").append(college.getMinRank2023()).append("）\n");
        }
        prompt.append("\n");

        prompt.append("## 热门专业参考\n");
        prompt.append(String.join("、", popularMajors)).append("\n\n");

        prompt.append("## 输出要求\n");
        prompt.append("请输出15-20个志愿推荐，按照以下JSON格式：\n");
        prompt.append("```json\n");
        prompt.append("{\n");
        prompt.append("  \"recommendations\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"序号\": 1,\n");
        prompt.append("      \"学校名称\": \"学校全称\",\n");
        prompt.append("      \"专业名称\": \"专业全称\",\n");
        prompt.append("      \"录取概率\": \"百分比，如85%\",\n");
        prompt.append("      \"风险等级\": \"冲/稳/保\",\n");
        prompt.append("      \"推荐理由\": \"简短理由，不超过50字\",\n");
        prompt.append("      \"匹配度评分\": \"1-10分，越高越匹配\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"analysis\": {\n");
        prompt.append("    \"冲的数量\": 5,\n");
        prompt.append("    \"稳的数量\": 10,\n");
        prompt.append("    \"保的数量\": 5,\n");
        prompt.append("    \"总体建议\": \"总体填报建议\"\n");
        prompt.append("  }\n");
        prompt.append("}\n");
        prompt.append("```\n\n");

        prompt.append("## 推荐原则\n");
        prompt.append("1. 按照'冲稳保'策略：冲（录取概率<30%），稳（30%-80%），保（>80%）\n");
        prompt.append("2. 必须考虑选考科目要求\n");
        prompt.append("3. 考虑院校层次梯度\n");
        prompt.append("4. 结合考生偏好和未来就业前景\n");
        prompt.append("5. 浙江省内院校和考生偏好地域的院校优先\n");

        return prompt.toString();
    }

    private List<Recommendation> parseAiResponse(String response, Student student) {
        List<Recommendation> recommendations = new ArrayList<>();

        try {
            log.debug("开始解析AI响应: {}", response.substring(0, Math.min(500, response.length())));

            // 提取JSON部分
            String jsonStr = response;
            int jsonStart = response.indexOf("{");
            int jsonEnd = response.lastIndexOf("}");

            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonStr = response.substring(jsonStart, jsonEnd + 1);
            }

            // 尝试解析为AiResponse对象
            AiResponse aiResponse = objectMapper.readValue(jsonStr, AiResponse.class);

            if (aiResponse != null && aiResponse.getRecommendations() != null) {
                int sequence = 1;
                for (AiResponse.AiRecommendation aiRec : aiResponse.getRecommendations()) {
                    String schoolName = aiRec.get学校名称();

                    // 查找院校信息
                    Optional<College> collegeOpt = findCollegeByName(schoolName);

                    if (collegeOpt.isPresent()) {
                        College college = collegeOpt.get();
                        Recommendation recommendation = createRecommendation(
                                sequence, student, college, aiRec.get专业名称(), aiRec.get录取概率()
                        );
                        recommendation.setRecommendationReason(aiRec.get推荐理由());
                        recommendation.setMatchScore(aiRec.get匹配度评分());
                        recommendations.add(recommendation);
                        sequence++;
                    } else {
                        log.warn("未找到院校信息: {}", schoolName);
                    }
                }
            }

        } catch (Exception e) {
            log.error("解析AI响应失败，尝试备用解析方法: {}", e.getMessage());

            // 备用解析方法：直接使用正则表达式提取
            try {
                recommendations = parseAiResponseWithRegex(response, student);
            } catch (Exception ex) {
                log.error("备用解析方法也失败: {}", ex.getMessage());
            }
        }

        return recommendations;
    }

    private List<Recommendation> parseAiResponseWithRegex(String response, Student student) {
        List<Recommendation> recommendations = new ArrayList<>();

        try {
            // 使用正则表达式提取学校名称和专业名称
            // 匹配模式：学校名称-专业名称 或 "学校名称"、"专业名称"
            String[] lines = response.split("\n");

            int sequence = 1;
            for (String line : lines) {
                if (line.contains("大学") && (line.contains("学院") || line.contains("专业"))) {
                    // 尝试提取学校名称和专业名称
                    String schoolName = null;
                    String majorName = "未指定专业";

                    // 简单的提取逻辑
                    String[] parts = line.split("[-\\s]");
                    for (String part : parts) {
                        if (part.contains("大学") || part.contains("学院")) {
                            schoolName = part;
                        } else if (part.length() > 2 && !part.contains("概率") && !part.contains("理由")) {
                            majorName = part;
                        }
                    }

                    if (schoolName != null) {
                        Optional<College> collegeOpt = findCollegeByName(schoolName);
                        if (collegeOpt.isPresent()) {
                            Recommendation rec = createRecommendation(
                                    sequence, student, collegeOpt.get(), majorName, "50%"
                            );
                            rec.setRecommendationReason("AI智能推荐");
                            recommendations.add(rec);
                            sequence++;
                        }
                    }
                }

                if (sequence > 15) break; // 最多15个
            }
        } catch (Exception e) {
            log.error("正则解析失败: {}", e.getMessage());
        }

        return recommendations;
    }

    private Optional<College> findCollegeByName(String schoolName) {
        return colleges.stream()
                .filter(college -> schoolName.contains(college.getName()) || college.getName().contains(schoolName))
                .findFirst();
    }

    private List<Recommendation> generateLocalRecommendations(Student student) {
        List<Recommendation> recommendations = new ArrayList<>();

        // 筛选符合条件的院校
        List<College> filteredColleges = colleges.stream()
                .filter(college -> {
                    // 分数筛选：考生分数在院校分数线±30分范围内
                    int scoreDiff = student.getScore() - college.getMinScore2023();
                    return scoreDiff >= -30;
                })
                .filter(college -> {
                    // 地域筛选
                    return student.getPreferredRegions().contains(college.getProvince());
                })
                .sorted((c1, c2) -> {
                    // 按分数差排序（正数越大越安全）
                    int diff1 = student.getScore() - c1.getMinScore2023();
                    int diff2 = student.getScore() - c2.getMinScore2023();
                    return Integer.compare(diff2, diff1); // 降序
                })
                .limit(20)  // 限制20个
                .collect(Collectors.toList());

        // 为每个院校生成推荐
        int sequence = 1;
        for (College college : filteredColleges) {
            // 选择专业
            String major = selectMajor(student, sequence);

            // 创建推荐
            Recommendation recommendation = createRecommendation(
                    sequence, student, college, major, null
            );
            recommendations.add(recommendation);
            sequence++;
        }

        // 按风险等级排序：冲、稳、保
        recommendations.sort((r1, r2) -> {
            String risk1 = r1.getRiskLevel();
            String risk2 = r2.getRiskLevel();

            // 风险等级排序：冲(1) < 稳(2) < 保(3)
            Map<String, Integer> riskOrder = new HashMap<>();
            riskOrder.put("冲", 1);
            riskOrder.put("稳", 2);
            riskOrder.put("保", 3);

            int order1 = riskOrder.getOrDefault(risk1, 2);
            int order2 = riskOrder.getOrDefault(risk2, 2);

            if (order1 != order2) {
                return Integer.compare(order1, order2);
            } else {
                // 同等级按概率降序
                double prob1 = parseProbability(r1.getActualProbability());
                double prob2 = parseProbability(r2.getActualProbability());
                return Double.compare(prob2, prob1);
            }
        });

        // 重新编号
        for (int i = 0; i < recommendations.size(); i++) {
            recommendations.get(i).setSequence(i + 1);
        }

        return recommendations;
    }

    private double parseProbability(String probStr) {
        try {
            return Double.parseDouble(probStr.replace("%", "")) / 100.0;
        } catch (Exception e) {
            return 0.5;
        }
    }

    private Recommendation createRecommendation(int sequence, Student student,
                                                College college, String major, String aiProbability) {
        // 计算实际录取概率
        double probability = calculateProbability(student, college);
        DecimalFormat df = new DecimalFormat("0.0%");
        String actualProbability = df.format(probability);

        // 确定风险等级
        String riskLevel;
        if (probability < 0.3) {
            riskLevel = "冲";
        } else if (probability < 0.8) {
            riskLevel = "稳";
        } else {
            riskLevel = "保";
        }

        // 计算匹配度
        int matchScore = calculateMatchScore(student, college, major);

        // 生成推荐理由
        String recommendationReason = generateRecommendationReason(student, college, probability);

        // 生成建议
        String suggestion = generateSuggestion(probability, student.getRiskAttitude());

        return Recommendation.builder()
                .sequence(sequence)
                .schoolName(college.getName())
                .majorName(major)
                .province(college.getProvince())
                .city(college.getCity())
                .schoolType(college.getType())
                .aiProbability(aiProbability != null ? aiProbability : "本地计算")
                .actualProbability(actualProbability)
                .riskLevel(riskLevel)
                .minScore2023(college.getMinScore2023())
                .minRank2023(college.getMinRank2023())
                .scoreDifference(student.getScore() - college.getMinScore2023())
                .matchScore(matchScore + "/10")
                .recommendationReason(recommendationReason)
                .suggestion(suggestion)
                .build();
    }

    private double calculateProbability(Student student, College college) {
        int scoreDiff = student.getScore() - college.getMinScore2023();

        if (scoreDiff >= 30) return 0.95;  // 95%
        if (scoreDiff >= 20) return 0.85;  // 85%
        if (scoreDiff >= 10) return 0.70;  // 70%
        if (scoreDiff >= 0) return 0.55;   // 55%
        if (scoreDiff >= -10) return 0.30; // 30%
        if (scoreDiff >= -20) return 0.15; // 15%
        return 0.05;  // 5%
    }

    private String selectMajor(Student student, int index) {
        // 优先使用考生偏好的专业
        if (student.getPreferredMajors() != null && !student.getPreferredMajors().isEmpty()) {
            int majorIndex = (index - 1) % student.getPreferredMajors().size();
            return student.getPreferredMajors().get(majorIndex);
        }

        // 否则使用热门专业
        int majorIndex = (index - 1) % popularMajors.size();
        return popularMajors.get(majorIndex);
    }

    private int calculateMatchScore(Student student, College college, String major) {
        int score = 5; // 基础分

        // 地域匹配（+2分）
        if (student.getPreferredRegions() != null &&
                student.getPreferredRegions().contains(college.getProvince())) {
            score += 2;
        }

        // 专业匹配（+2分）
        if (student.getPreferredMajors() != null &&
                student.getPreferredMajors().stream().anyMatch(major::contains)) {
            score += 2;
        }

        // 分数优势（+1分）
        int scoreDiff = student.getScore() - college.getMinScore2023();
        if (scoreDiff > 10) {
            score += 1;
        }

        return Math.min(score, 10);
    }

    private String generateRecommendationReason(Student student, College college, double probability) {
        List<String> reasons = new ArrayList<>();

        int scoreDiff = student.getScore() - college.getMinScore2023();
        if (scoreDiff > 20) {
            reasons.add("分数优势明显");
        } else if (scoreDiff > 0) {
            reasons.add("分数匹配良好");
        }

        if (student.getPreferredRegions() != null &&
                student.getPreferredRegions().contains(college.getProvince())) {
            reasons.add("地域符合偏好");
        }

        if (probability > 0.8) {
            reasons.add("录取把握大");
        } else if (probability > 0.5) {
            reasons.add("录取机会较大");
        }

        if (college.getType() != null) {
            if (college.getType().contains("985")) {
                reasons.add("985高校");
            } else if (college.getType().contains("211")) {
                reasons.add("211高校");
            } else if (college.getType().contains("双一流")) {
                reasons.add("双一流学科");
            }
        }

        return reasons.isEmpty() ? "综合条件匹配" : String.join("，", reasons);
    }

    private String generateSuggestion(double probability, String riskAttitude) {
        if ("conservative".equals(riskAttitude)) {
            if (probability < 0.5) return "风险较高，保守型考生谨慎填报";
            if (probability < 0.8) return "相对稳妥，建议填报";
            return "非常安全，可作为保底";
        } else if ("aggressive".equals(riskAttitude)) {
            if (probability < 0.4) return "可冲刺尝试，适合冒险型考生";
            if (probability < 0.7) return "稳妥选择，录取机会较大";
            return "保底稳妥，录取把握大";
        } else {
            // balanced
            if (probability < 0.3) return "冲刺选项，适合放在前面";
            if (probability < 0.8) return "稳妥选项，建议重点考虑";
            return "保底选项，确保有学上";
        }
    }
}