package com.gaokao.recommend.service;

import com.gaokao.recommend.model.Recommendation;
import com.gaokao.recommend.model.Student;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@Slf4j
public class ExcelExportService {

    public ByteArrayInputStream generateExcel(Student student, List<Recommendation> recommendations) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // 1. 创建推荐志愿表
            createRecommendationSheet(workbook, "推荐志愿表", recommendations);

            // 2. 按风险等级创建分表
            createRiskSheets(workbook, recommendations);

            // 3. 创建分析报告
            createAnalysisSheet(workbook, "分析报告", student, recommendations);

            // 4. 创建填报建议
            createSuggestionSheet(workbook, "填报建议");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            log.info("Excel文件生成成功，大小: {} bytes", out.size());
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            log.error("生成Excel文件失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void createRecommendationSheet(Workbook workbook, String sheetName,
                                           List<Recommendation> recommendations) {
        Sheet sheet = workbook.createSheet(sheetName);

        // 创建表头样式
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 创建表头
        String[] headers = {
                "志愿序号", "学校名称", "专业名称", "所在省份", "所在城市",
                "学校类型", "AI预测概率", "实际计算概率", "风险等级",
                "2023最低分", "2023最低位次", "分数差异", "匹配度评分",
                "推荐理由", "填报建议"
        };

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 创建数据行
        int rowNum = 1;
        for (Recommendation rec : recommendations) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(rec.getSequence());
            row.createCell(1).setCellValue(rec.getSchoolName());
            row.createCell(2).setCellValue(rec.getMajorName());
            row.createCell(3).setCellValue(rec.getProvince());
            row.createCell(4).setCellValue(rec.getCity());
            row.createCell(5).setCellValue(rec.getSchoolType());
            row.createCell(6).setCellValue(rec.getAiProbability());
            row.createCell(7).setCellValue(rec.getActualProbability());
            row.createCell(8).setCellValue(rec.getRiskLevel());

            if (rec.getMinScore2023() != null) {
                row.createCell(9).setCellValue(rec.getMinScore2023());
            }

            if (rec.getMinRank2023() != null) {
                row.createCell(10).setCellValue(rec.getMinRank2023());
            }

            if (rec.getScoreDifference() != null) {
                row.createCell(11).setCellValue(rec.getScoreDifference());
            }

            row.createCell(12).setCellValue(rec.getMatchScore());
            row.createCell(13).setCellValue(rec.getRecommendationReason());
            row.createCell(14).setCellValue(rec.getSuggestion());
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createRiskSheets(Workbook workbook, List<Recommendation> recommendations) {
        String[] riskLevels = {"冲", "稳", "保"};

        for (String risk : riskLevels) {
            List<Recommendation> filtered = recommendations.stream()
                    .filter(r -> risk.equals(r.getRiskLevel()))
                    .toList();

            if (!filtered.isEmpty()) {
                String sheetName = risk + "志愿(" + filtered.size() + "个)";
                createRecommendationSheet(workbook, sheetName, filtered);
            }
        }
    }

    private void createAnalysisSheet(Workbook workbook, String sheetName,
                                     Student student, List<Recommendation> recommendations) {
        Sheet sheet = workbook.createSheet(sheetName);

        // 创建标题样式
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);

        int rowNum = 0;

        // 考生信息标题
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("考生信息分析报告");
        titleCell.setCellStyle(titleStyle);

        // 考生信息
        rowNum++; // 空行
        rowNum = addKeyValue(sheet, rowNum, "考生姓名", student.getName());
        rowNum = addKeyValue(sheet, rowNum, "高考分数", student.getScore() + "分");
        rowNum = addKeyValue(sheet, rowNum, "全省位次", student.getRank() + "名");
        rowNum = addKeyValue(sheet, rowNum, "选考科目", String.join("、", student.getSelectedSubjects()));
        rowNum = addKeyValue(sheet, rowNum, "偏好地域", String.join("、", student.getPreferredRegions()));
        rowNum = addKeyValue(sheet, rowNum, "偏好专业", String.join("、", student.getPreferredMajors()));

        rowNum++; // 空行

        // 推荐统计标题
        Row statsTitle = sheet.createRow(rowNum++);
        Cell statsCell = statsTitle.createCell(0);
        statsCell.setCellValue("推荐统计");
        statsCell.setCellStyle(titleStyle);

        long chongCount = recommendations.stream().filter(r -> "冲".equals(r.getRiskLevel())).count();
        long wenCount = recommendations.stream().filter(r -> "稳".equals(r.getRiskLevel())).count();
        long baoCount = recommendations.stream().filter(r -> "保".equals(r.getRiskLevel())).count();

        rowNum = addKeyValue(sheet, rowNum, "推荐总数", recommendations.size() + "个");
        rowNum = addKeyValue(sheet, rowNum, "冲刺志愿（冲）", chongCount + "个");
        rowNum = addKeyValue(sheet, rowNum, "稳妥志愿（稳）", wenCount + "个");
        rowNum = addKeyValue(sheet, rowNum, "保底志愿（保）", baoCount + "个");

        // 计算平均录取概率
        if (!recommendations.isEmpty()) {
            double avgProb = recommendations.stream()
                    .mapToDouble(r -> {
                        try {
                            String probStr = r.getActualProbability();
                            return Double.parseDouble(probStr.replace("%", "")) / 100.0;
                        } catch (Exception e) {
                            return 0.5;
                        }
                    })
                    .average()
                    .orElse(0.5);

            rowNum = addKeyValue(sheet, rowNum, "平均录取概率", String.format("%.1f%%", avgProb * 100));
        }

        // 自动调整列宽
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void createSuggestionSheet(Workbook workbook, String sheetName) {
        Sheet sheet = workbook.createSheet(sheetName);

        String[][] suggestions = {
                {"填报策略", "具体建议"},
                {"1. 冲的志愿（前20%）", "选择录取概率30%以下但心仪的院校，梦想还是要有的"},
                {"2. 稳的志愿（中间50%）", "选择录取概率30%-80%的匹配院校，这是录取的主力"},
                {"3. 保的志愿（后30%）", "选择录取概率80%以上的保底院校，确保有学上"},
                {"4. 注意事项", "①检查选考科目要求 ②注意学费标准 ③考虑就业前景 ④参考往年数据"},
                {"5. 浙江省志愿特点", "浙江省实行80个平行志愿，建议按照'冲-稳-保'顺序填报"},
                {"6. 填报时间", "注意把握各批次填报时间，不要错过截止日期"}
        };

        for (int i = 0; i < suggestions.length; i++) {
            Row row = sheet.createRow(i);
            row.createCell(0).setCellValue(suggestions[i][0]);
            row.createCell(1).setCellValue(suggestions[i][1]);
        }

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private int addKeyValue(Sheet sheet, int rowNum, String key, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(key);
        row.createCell(1).setCellValue(value);
        return rowNum + 1;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 添加边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }
}